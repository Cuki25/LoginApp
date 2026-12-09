# MedKit Authorization Architecture

**Last Updated:** December 9, 2026  
**Status:** DESIGN REVIEW & IMPLEMENTATION IN PROGRESS  

---

## CRITICAL SECURITY FINDING

The current authorization model has a **critical vulnerability**:

### Current Implementation (INSECURE)
- Role assignment uses hardcoded email addresses in `RoleConfig.kt`
- Roles are stored in Firestore user documents
- Firestore security rules check the user's own document for their role
- **Problem:** A malicious student can modify their own Firestore document to change `role: "STUDENT"` to `role: "SUPER_ADMIN"`

### Root Cause
Firestore security rules cannot reference the document being written to determine authorization for that same write. This creates a circular dependency:
- "Only admins can write admin role" → But we determine admin status by reading the role field → But a user can write that field first

---

## APPROVED AUTHORIZATION ARCHITECTURE

### Phase 1A: Immediate Mitigation (Firebase Custom Claims)

**Decision:** Use Firebase Authentication Custom Claims as the source of truth for privileged roles.

#### Implementation Plan

**Backend (Ktor + Firebase Admin SDK):**
1. Add Firebase Admin SDK dependency to `backend/build.gradle.kts`
2. Store Firebase service account key securely (not in repository)
3. Implement `/admin/users/{uid}/role` endpoint (Super Admin only)
4. Implement custom claims management:
   - `setCustomClaims(uid, { role: "GUARD" })`
   - Verify caller is authenticated Super Admin
   - Audit all role assignments

**Firestore Rules:**
```javascript
function hasRole(role) {
  return request.auth != null 
    && request.auth.token.role == role;  // Read from custom claims, not Firestore
}
```

**Android Client:**
1. After login, force token refresh: `auth.currentUser?.getIdToken(true)`
2. Read role from token claims: `user.getIdToken(false).result.claims["role"]`
3. Store role in SessionManager (read-only from token)
4. Remove role write operations from client code

**Bootstrap Process:**
1. First Super Admin provisioned via Firebase Admin SDK script or backend seed
2. Super Admin can then assign GUARD and NURSE roles via dashboard
3. Students automatically get no custom claims (default to STUDENT)

#### Security Properties
✅ Students cannot modify their own role  
✅ Role changes require backend authentication  
✅ Firestore rules trust token claims (cryptographically signed by Firebase)  
✅ Offline clients cannot forge claims  
✅ Token refresh propagates role changes within ~1 hour  

---

### Phase 1B: Trusted Staff Authentication

**Problem:** Four-digit PINs are low-entropy credentials vulnerable to brute force.

**Solution:** Server-side PIN verification with rate limiting.

#### Implementation

**Backend Endpoints:**
```
POST /staff/auth/verify-pin
- Input: { employeeId, pin, deviceId }
- Rate limit: 5 attempts per 10 minutes per employee
- Output: { success, sessionToken, lockoutUntil }

POST /staff/auth/claim-session  
- Input: { profileId, deviceId, sessionToken }
- Verify session token signature
- Atomically claim device session
- Output: { staffProfile }

POST /staff/auth/release-session
- Input: { profileId, sessionToken }
- Clear activeDeviceId and activeSessionToken
```

**Security Rules:**
```javascript
// Staff profiles: prevent direct PIN access
match /staff_profiles/{profileId} {
  allow read: if hasRole('GUARD') || hasRole('NURSE') || hasRole('SUPER_ADMIN');
  
  // Block direct PIN hash reads
  allow get: if hasRole('SUPER_ADMIN')
    && !request.fieldMask.hasAny(['pinHash', 'pinSalt']);
  
  // Block client-side PIN verification
  allow update: if false;  // All updates via backend
}
```

**Client Changes:**
1. Remove BCrypt from Android dependencies
2. Remove client-side PIN verification
3. Call `/staff/auth/verify-pin` endpoint
4. Store returned session token in SessionManager
5. Include session token in all privileged operations

#### Security Properties
✅ PIN hashes never transmitted to client  
✅ Brute force attempts blocked server-side  
✅ Lockout enforcement cannot be bypassed  
✅ Session tokens cryptographically secure  
✅ Device binding prevents session theft  

---

### Phase 1C: Individual Staff Identity Binding

**Problem:** Current implementation allows any authenticated staff to claim any profile.

**Solution:** Bind staff profiles to Firebase Auth UIDs.

#### Implementation

**Data Model Change:**
```kotlin
data class StaffProfile(
    val profileId: String,
    val authUid: String,  // ← NEW: Firebase Auth UID of this staff member
    val employeeId: String,
    val role: String,  // GUARD or NURSE
    // ... existing fields
)
```

**Registration Flow:**
1. Staff member creates Firebase Auth account with institutional email
2. Super Admin approves enrollment
3. Backend links `authUid` to staff profile
4. Backend sets custom claims: `{ role: "GUARD", profileId: "GUARD_STI_GC_001" }`

**Session Validation:**
```javascript
// Firestore rule
function getStaffProfile() {
  return get(/databases/$(database)/documents/staff_profiles/$(request.auth.token.profileId));
}

function isAuthenticatedStaff() {
  return request.auth != null
    && request.auth.token.profileId != null
    && getStaffProfile().data.authUid == request.auth.uid
    && getStaffProfile().data.accountStatus == 'ACTIVE';
}
```

#### Security Properties
✅ One Firebase account per staff member  
✅ Profile cannot be impersonated  
✅ Token claims include verified profile ID  
✅ Session claims validated against Firestore binding  

---

## MEDICAL INFORMATION PRIVACY

### Problem: Field-Level Access Control

Firestore security rules operate at document level, not field level.

**Current Vulnerability:**
- Guard role can read entire user document
- User document contains medical fields
- UI hiding fields is insufficient

### Solution: Separate Collections

**New Collection Structure:**
```
users/{uid}
  ├─ uid, email, role, accountStatus
  ├─ studentNumber, campus, fullName
  ├─ academicLevel, course, yearLevel
  ├─ emergencyContactName, emergencyContactPhone
  
users/{uid}/medical_profile (subcollection)
  ├─ bloodType, allergies, medicalConditions
  ├─ medications, chronicConditions
  ├─ bloodType_enc, allergies_enc, etc.
  
users/{uid}/sos_emergency_view (computed document)
  ├─ studentNumber, fullName, campus
  ├─ bloodType (plain), allergies (keywords only)
  ├─ emergencyContactName, emergencyContactPhone
  ├─ lastKnownFloor, lastKnownLocation
```

**Access Rules:**
```javascript
// Main profile
match /users/{userId} {
  allow read: if isOwner(userId) || hasRole('SUPER_ADMIN');
  allow get: if hasRole('GUARD');  // Limited academic info only
}

// Medical subcollection
match /users/{userId}/medical_profile/{docId} {
  allow read: if isOwner(userId);
  allow read: if hasRole('NURSE');  // Authorized clinical access
  allow read: if hasRole('SUPER_ADMIN');  // Oversight
}

// Emergency view (SOS situations)
match /users/{userId}/sos_emergency_view/current {
  allow read: if hasRole('GUARD') || hasRole('NURSE');
  // Computed server-side during SOS activation
  // Contains only emergency-relevant minimized data
}
```

**Migration Required:**
1. Create medical_profile subcollections
2. Move sensitive fields from users to medical_profile
3. Update StudentRepository
4. Update Guard lookup interface
5. Update Nurse clinical interface

---

## AUDIT SYSTEM TRUSTWORTHINESS

### Problem: Client-Generated Audit Logs

Current rules allow any authenticated user to create audit logs:
```javascript
match /audit_logs/{logId} {
  allow create: if request.auth != null;  // ← INSUFFICIENT
}
```

**Vulnerability:** Malicious users can:
- Fabricate audit entries with false actor identities
- Create misleading audit trails
- Hide actual actions among fake entries

### Solution: Server-Generated Audit Entries

**Backend Implementation:**
```kotlin
// AuditService.kt
suspend fun logAction(
    actorUid: String,
    actorRole: String,
    actionType: String,
    targetId: String,
    outcome: String,
    metadata: Map<String, Any> = emptyMap()
) {
    val auditLog = AuditLog(
        logId = UUID.randomUUID().toString(),
        actorUid = actorUid,  // From verified JWT token
        actorRole = actorRole,  // From verified custom claims
        actionType = actionType,
        targetId = targetId,
        outcome = outcome,
        metadata = metadata,
        timestamp = FieldValue.serverTimestamp(),
        source = "BACKEND"  // Trusted marker
    )
    
    firestore.collection("audit_logs")
        .document(auditLog.logId)
        .set(auditLog)
}
```

**Security Rules:**
```javascript
match /audit_logs/{logId} {
  allow read: if hasRole('SUPER_ADMIN');
  allow read: if hasRole('GUARD') || hasRole('NURSE')
    && resource.data.actorUid == request.auth.uid;
  
  allow create: if false;  // Only backend can create
  allow update, delete: if false;  // Immutable
}
```

**Critical Actions Requiring Audit:**
- Staff role assignment/revocation
- PIN reset approval/rejection
- Staff account suspension/reactivation
- Student account status changes
- Medical profile access (Nurse)
- Student lookup (Guard restricted view)
- Incident assignment/escalation/resolution
- Clinic status changes
- Administrative configuration changes

---

## IMPLEMENTATION PRIORITY

**Phase 1A (Critical - Block Current Vulnerability):**
1. ✅ Document vulnerability
2. ⚠️ **IMPLEMENT FIREBASE CUSTOM CLAIMS** ← CURRENT TASK
3. Update Firestore rules to check token claims
4. Update Android client to read claims
5. Implement Super Admin role management endpoint
6. Bootstrap first Super Admin account
7. Test role enforcement

**Phase 1B (High Priority):**
1. Implement server-side PIN verification
2. Remove client-side BCrypt
3. Implement session token system
4. Update staff authentication flow
5. Test PIN brute force protection

**Phase 1C (High Priority):**
1. Add authUid to StaffProfile
2. Implement staff enrollment flow
3. Update session validation
4. Test profile impersonation prevention

**Phase 1D (High Priority):**
1. Separate medical information collection
2. Update security rules
3. Migrate existing data
4. Update repositories
5. Test field-level access control

**Phase 1E (Medium Priority):**
1. Implement server-side audit service
2. Update security rules (block client audit creation)
3. Add audit calls to critical operations
4. Test audit integrity

---

## BLOCKERS & EXTERNAL DEPENDENCIES

**Required for Phase 1A:**
- Firebase service account JSON key
- Backend deployment environment
- Super Admin bootstrap mechanism

**Required for Phase 1B:**
- Backend session storage (Firestore or Redis)
- Rate limiting implementation
- Token generation library

**Required for Phase 1D:**
- Data migration strategy approval
- Backup of production data
- Rollback plan

---

## NEXT ACTIONABLE TASK

**IMMEDIATE:** Implement Firebase Admin SDK integration in backend

1. Add dependency to `backend/build.gradle.kts`
2. Create `backend/src/main/kotlin/com/medkit/firebase/FirebaseAdmin.kt`
3. Create secure service account key storage mechanism
4. Implement role management endpoints
5. Update Firestore rules
6. Update Android client authentication flow
7. Create Super Admin bootstrap script

**STATUS:** Starting implementation now.
