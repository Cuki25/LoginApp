# MedKit Backend Security Architecture

## Firebase Admin SDK Integration

The MedKit backend uses Firebase Admin SDK to implement trusted authorization that cannot be bypassed by malicious clients.

### Why Firebase Admin SDK?

**Problem:** Firestore security rules alone cannot prevent privilege escalation because:
1. Rules operate at document level, not field level
2. A user document cannot securely determine its own write permissions
3. Clients can modify their Firestore user document to change their role

**Solution:** Firebase Custom Claims provide cryptographically signed, server-only role assignments:
- Set via Firebase Admin SDK (backend only)
- Included in user's ID token (signed by Firebase)
- Read by Firestore security rules from `request.auth.token.role`
- Cannot be forged or modified by clients

---

## Setup Instructions

### 1. Generate Firebase Service Account Key

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Select your project
3. Go to **Project Settings** → **Service Accounts**
4. Click **Generate New Private Key**
5. Save the JSON file securely (DO NOT commit to repository)

### 2. Configure Backend

Create or update `backend/.env`:

```env
# Firebase Admin SDK
FIREBASE_SERVICE_ACCOUNT_KEY=/path/to/your/serviceAccountKey.json

# Or use environment variable directly (for production):
# export FIREBASE_SERVICE_ACCOUNT_KEY=/secure/path/serviceAccountKey.json
```

**Security:** Never commit service account keys to version control!

Add to `.gitignore`:
```
*serviceAccountKey.json
*firebase-adminsdk*.json
```

### 3. Start the Backend

```bash
cd backend
./gradlew run
```

Verify initialization:
```
[FirebaseAdmin] Initializing with service account: /path/to/serviceAccountKey.json
[FirebaseAdmin] Successfully initialized
```

---

## Role Management

### Bootstrap First Super Admin

**One-time setup after Firebase Admin SDK is configured:**

```bash
# User must already be registered in Firebase Auth
curl -X POST http://localhost:8080/admin/bootstrap \
  -H "Content-Type: application/json" \
  -d '{"email": "admin@example.com"}'
```

Response:
```json
{
  "success": true,
  "uid": "abc123",
  "email": "admin@example.com",
  "message": "Super Admin role assigned successfully"
}
```

**Security Note:** In production, protect this endpoint with:
- One-time secret token
- IP whitelist
- Disable after first use

### Assign Roles to Users

**Super Admin can assign roles via backend API:**

```bash
# Assign GUARD role
curl -X POST http://localhost:8080/admin/users/{uid}/role \
  -H "Content-Type: application/json" \
  -d '{"role": "GUARD"}'

# Assign NURSE role
curl -X POST http://localhost:8080/admin/users/{uid}/role \
  -H "Content-Type: application/json" \
  -d '{"role": "NURSE"}'

# Remove privileged role (set to STUDENT)
curl -X POST http://localhost:8080/admin/users/{uid}/role \
  -H "Content-Type: application/json" \
  -d '{"role": "STUDENT"}'
```

### Get User Information

```bash
# Get user by UID (includes custom claims)
curl http://localhost:8080/admin/users/{uid}

# Get user by email
curl http://localhost:8080/admin/users/email/user@example.com
```

---

## Client Integration

### Android App Changes Required

**1. Force Token Refresh After Login**

After successful Firebase Authentication, force token refresh to get custom claims:

```kotlin
val user = FirebaseAuth.getInstance().currentUser
val tokenResult = user?.getIdToken(true)?.await()  // force=true refreshes token
val role = tokenResult?.claims?.get("role") as? String ?: "STUDENT"
```

**2. Read Role from Token Claims (Not Firestore)**

```kotlin
// WRONG - reads from Firestore (user can modify)
val userDoc = firestore.collection("users").document(uid).get().await()
val role = userDoc.getString("role")  // ❌ INSECURE

// RIGHT - reads from token claims (cryptographically signed)
val tokenResult = auth.currentUser?.getIdToken(false)?.await()
val role = tokenResult?.claims?.get("role") as? String ?: "STUDENT"  // ✅ SECURE
```

**3. Update SessionManager**

```kotlin
data class SessionManager(
    val uid: String,
    val email: String,
    val role: UserRole,  // Read from token claims, not Firestore
    // ... other fields
)

// On login
suspend fun createSession(user: FirebaseUser): SessionManager {
    val tokenResult = user.getIdToken(true).await()  // Force refresh
    val role = UserRole.fromString(
        tokenResult.claims["role"] as? String ?: "STUDENT"
    )
    
    return SessionManager(
        uid = user.uid,
        email = user.email ?: "",
        role = role
    )
}
```

**4. Remove Client-Side Role Writes**

Remove any code that writes `role` field to Firestore:
```kotlin
// REMOVE THIS CODE
firestore.collection("users").document(uid).update("role", "SUPER_ADMIN")
```

---

## Firestore Security Rules

### Role Checking Function

```javascript
function hasRole(role) {
  return request.auth != null 
    && request.auth.token.role == role;  // Read from token claims
}

function isStudent() {
  return request.auth != null
    && (!('role' in request.auth.token) || request.auth.token.role == 'STUDENT');
}

function isGuard() { return hasRole('GUARD'); }
function isNurse() { return hasRole('NURSE'); }
function isSuperAdmin() { return hasRole('SUPER_ADMIN'); }
```

### Prevent Role Self-Assignment

```javascript
match /users/{userId} {
  // CRITICAL: Prevent users from setting privileged roles
  allow create: if request.auth != null 
    && request.resource.data.uid == request.auth.uid
    && (!('role' in request.resource.data) || request.resource.data.role == 'STUDENT');
  
  // Prevent role modification via Firestore
  allow update: if isOwner(userId) 
    && !request.resource.data.diff(resource.data).affectedKeys().hasAny(['role']);
}
```

---

## Audit Logging

### Server-Side Audit Generation

All security-sensitive operations are audited server-side:

```kotlin
// Example: Log role assignment
AuditService.logRoleAssignment(
    adminUid = adminUser.uid,
    targetUid = targetUser.uid,
    newRole = "GUARD",
    previousRole = "STUDENT"
)
```

### Audit Log Properties

- **Immutable:** Cannot be updated or deleted after creation
- **Trusted Source:** Only backend can create entries (marked `source: "BACKEND_TRUSTED"`)
- **Verified Identity:** Actor UID and role read from verified JWT token
- **No Sensitive Data:** Credentials, tokens, medical details excluded

### Audit Log Access

```javascript
match /audit_logs/{logId} {
  // Super Admin can read all logs
  allow read: if isSuperAdmin();
  
  // Staff can read their own action logs
  allow read: if isStaff() && resource.data.actorUid == request.auth.uid;
  
  // Only backend can create (clients blocked)
  allow create: if false;
  
  // Immutable
  allow update, delete: if false;
}
```

---

## Security Checklist

**Backend Setup:**
- [ ] Firebase Admin SDK initialized
- [ ] Service account key stored securely (not in git)
- [ ] First Super Admin bootstrapped
- [ ] Bootstrap endpoint secured or disabled
- [ ] Audit logging operational

**Android Client:**
- [ ] Token force-refresh on login implemented
- [ ] Role read from token claims (not Firestore)
- [ ] SessionManager updated
- [ ] Client-side role writes removed
- [ ] RoleConfig.kt usage reviewed (email hardcoding)

**Firestore:**
- [ ] Security rules deployed (use custom claims)
- [ ] Role self-assignment blocked
- [ ] Audit log client creation blocked
- [ ] Medical information separated (Phase 1D)
- [ ] Rules tested with Firebase Emulator

**Testing:**
- [ ] Student cannot modify their role
- [ ] Privileged operations require backend-assigned roles
- [ ] Token refresh propagates role changes
- [ ] Audit logs generated for critical actions
- [ ] Suspended accounts lose access immediately

---

## Troubleshooting

### "FirebaseAdmin not initialized"

**Cause:** `FIREBASE_SERVICE_ACCOUNT_KEY` environment variable not set or file not found.

**Solution:**
1. Generate service account key from Firebase Console
2. Set environment variable: `export FIREBASE_SERVICE_ACCOUNT_KEY=/path/to/key.json`
3. Verify file exists and is readable

### "User must refresh their token to see changes"

**Cause:** Custom claims updates don't apply to existing tokens immediately.

**Solution:**
Client must force token refresh:
```kotlin
user.getIdToken(true).await()  // force=true
```

Tokens auto-refresh every ~1 hour, but force refresh for immediate effect.

### "Permission denied" after role assignment

**Causes:**
1. Client hasn't refreshed token yet
2. Firestore rules not deployed
3. Rules still checking Firestore document instead of token claims

**Solution:**
1. Force token refresh in client
2. Deploy rules: `firebase deploy --only firestore:rules`
3. Verify rules use `request.auth.token.role`

---

## Production Deployment

### Environment Variables

Set in production environment (e.g., Render, Railway, Cloud Run):

```env
FIREBASE_SERVICE_ACCOUNT_KEY=/app/secrets/serviceAccountKey.json
```

### Secrets Management

**Option 1: Environment Variable (Base64)**
```bash
# Encode key file
base64 serviceAccountKey.json > key.base64

# Set environment variable
export FIREBASE_SERVICE_ACCOUNT_KEY_BASE64="<base64 content>"

# Decode in application startup
echo $FIREBASE_SERVICE_ACCOUNT_KEY_BASE64 | base64 -d > /tmp/serviceAccountKey.json
```

**Option 2: Secret Management Service**
- AWS Secrets Manager
- Google Cloud Secret Manager
- Azure Key Vault
- HashiCorp Vault

**Option 3: Mounted Volume**
- Kubernetes Secret
- Docker secret
- Render persistent disk

---

## Next Steps

**Phase 1B: Server-Side Staff PIN Verification** (see AUTHORIZATION_ARCHITECTURE.md)
**Phase 1C: Individual Staff Identity Binding**
**Phase 1D: Medical Information Privacy Separation**

