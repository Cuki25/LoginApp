# MedKit — Technical Design Document

**Version:** 1.0  
**Date:** December 9, 2026  
**Project:** MedKit Campus Emergency Response Application  

---

## 1. SYSTEM ARCHITECTURE OVERVIEW

MedKit follows a **layered client-server architecture** with:

### 1.1 Client Architecture (Android)
```
┌─────────────────────────────────────────────────────────────┐
│                     Presentation Layer                       │
│  (Jetpack Compose UI, Material 3, Navigation Compose)       │
├─────────────────────────────────────────────────────────────┤
│                     ViewModel Layer                          │
│    (State Management, UI Logic, Flow collectors)            │
├─────────────────────────────────────────────────────────────┤
│                    Repository Layer                          │
│  (Data abstraction, Business logic, Cache management)       │
├─────────────────────────────────────────────────────────────┤
│                   Data Source Layer                          │
│  ┌──────────────┬──────────────┬─────────────────────────┐ │
│  │   Firebase   │  EmailJS API │  Local Preferences      │ │
│  │  (Auth,      │  (OTP        │  (Session, Settings,    │ │
│  │  Firestore)  │  Service)    │  Device Trust)          │ │
│  └──────────────┴──────────────┴─────────────────────────┘ │
└─────────────────────────────────────────────────────────────┘
```

### 1.2 Backend Services
- **Firebase Authentication:** User identity management
- **Cloud Firestore:** Real-time NoSQL database with security rules
- **EmailJS:** OTP delivery service (or equivalent SMTP)
- **Firebase Cloud Messaging (FCM):** Push notifications
- **Optional Ktor Backend:** Trusted operations, PIN verification, role assignment

### 1.3 Key Design Principles
1. **Separation of Concerns:** Clear boundaries between UI, business logic, and data
2. **Single Source of Truth:** Firestore as authoritative data source
3. **Unidirectional Data Flow:** UI observes state; events flow to ViewModels
4. **Offline-First for Reference Content:** First-aid and hospital data cached locally
5. **Real-Time for Emergency Operations:** Firestore snapshot listeners for incidents
6. **Defense in Depth:** Client + server-side authorization

---

## 2. AUTHENTICATION & AUTHORIZATION ARCHITECTURE

### 2.1 Current State (Problems Identified)
- ❌ **Email-based role assignment is insecure** (RoleConfig.kt)
- ❌ Client-side role checks can be bypassed
- ❌ Station accounts share credentials across devices
- ❌ PIN verification happens client-side (can be manipulated)
- ❌ No Firebase custom claims for roles

### 2.2 Target Architecture

#### Phase 1: Improved Client-Side (Capstone Demo)
```
┌──────────────────────────────────────────────────────────────┐
│  1. User authenticates with Firebase Auth                    │
│     (email/password)                                          │
├──────────────────────────────────────────────────────────────┤
│  2. Client fetches user document from Firestore              │
│     - Check 'role' field (STUDENT/GUARD/NURSE/SUPER_ADMIN)   │
│     - Check 'accountStatus' (active/suspended)               │
├──────────────────────────────────────────────────────────────┤
│  3. For GUARD/NURSE: Navigate to StationProfilePicker        │
│     - Display approved staff profiles                        │
│     - User selects profile and enters PIN                    │
├──────────────────────────────────────────────────────────────┤
│  4. Client verifies PIN against Firestore staff_profiles     │
│     - Check attemptCount and lockoutUntil                    │
│     - Verify hashed PIN (bcrypt or PBKDF2)                   │
│     - Claim device session (atomic update)                   │
├──────────────────────────────────────────────────────────────┤
│  5. Session established with role context                    │
│     - SessionManager stores: uid, role, staffProfileId       │
│     - Firestore security rules enforce role-based access     │
└──────────────────────────────────────────────────────────────┘
```

#### Phase 2: Production (Future Enhancement)
- Move to **Firebase Custom Claims** for role assignment
- Use **Ktor backend** or **Cloud Functions** for:
  - PIN verification with rate limiting
  - Role assignment by Super Admin
  - Device session management with TTL
- Implement **refresh token rotation**

### 2.3 Role Assignment Strategy

#### Super Admin Creation (One-Time Setup)
```kotlin
// Manual script or Cloud Function (not in-app)
admin.auth().setCustomUserClaims(uid, { role: 'SUPER_ADMIN' })
db.collection('users').doc(uid).set({
    role: 'SUPER_ADMIN',
    email: 'admin@sticollege.edu.ph',
    accountStatus: 'active',
    createdAt: FieldValue.serverTimestamp()
})
```

#### Staff Account Creation Workflow
```
1. Super Admin creates station account (medkit.guards@gmail.com)
2. Super Admin creates staff profile:
   - name, employeeId, station, PIN
3. Staff profile document:
   {
     profileId: 'guard_001',
     name: 'Juan Dela Cruz',
     employeeId: 'EMP-2024-001',
     station: 'GUARD',
     pinHash: '<bcrypt_hash>',
     accountStatus: 'pending_approval',
     createdBy: 'super_admin_uid',
     createdAt: <timestamp>
   }
4. Super Admin approves: accountStatus → 'active'
5. Staff can now authenticate through StationProfilePicker
```

### 2.4 Session Management

#### Device Session Model
```kotlin
data class StaffSession(
    val profileId: String,
    val deviceId: String,
    val deviceLabel: String,  // e.g., "Samsung Galaxy A54"
    val sessionToken: String, // UUID generated per session
    val createdAt: Timestamp,
    val lastActivity: Timestamp,
    val status: String        // "active" | "revoked"
)

// Firestore: staff_profiles/{profileId}/sessions/{sessionToken}
```

#### Single-Device Enforcement
```kotlin
// When staff selects profile and enters PIN:
fun claimDeviceSession(profileId: String, deviceId: String): Result {
    return firestore.runTransaction { transaction ->
        val profileRef = db.collection("staff_profiles").document(profileId)
        val profile = transaction.get(profileRef)
        
        val activeDevice = profile.getString("activeDeviceId")
        
        if (activeDevice != null && activeDevice != deviceId) {
            return@runTransaction Result.failure("Another device is active")
        }
        
        val newSessionToken = UUID.randomUUID().toString()
        transaction.update(profileRef, mapOf(
            "activeDeviceId" to deviceId,
            "activeSessionToken" to newSessionToken,
            "lastActivity" to FieldValue.serverTimestamp()
        ))
        
        return@runTransaction Result.success(newSessionToken)
    }
}
```

---

## 3. FIRESTORE DATABASE SCHEMA

### 3.1 Collections Overview
```
firestore/
├── users/                      # Student accounts
├── staff_profiles/             # Guard & Nurse personnel
│   └── {profileId}/
│       └── sessions/           # Active device sessions (subcollection)
├── incidents/                  # Emergency SOS and reports
│   └── {incidentId}/
│       ├── events/             # Status change timeline (subcollection)
│       └── notes/              # Staff documentation (subcollection)
├── conversations/              # Emergency messaging threads
│   └── {conversationId}/
│       └── messages/           # Individual messages (subcollection)
├── clinic_status/              # Nurse station availability
├── pin_reset_requests/         # Staff PIN recovery
├── audit_logs/                 # System audit trail
├── hospitals/                  # Hospital directory
├── campus_config/              # Campus settings
└── app_settings/               # Application configuration
```

### 3.2 Core Collections (Detailed)

#### **users/** (Student Accounts)
```json
{
  "uid": "firebase_auth_uid",
  "email": "juan.delacruz@sticollege.edu.ph",
  "role": "STUDENT",
  "accountStatus": "active",
  
  // Identity
  "studentNumber": "2024-123456",
  "campus": "STI Global City",
  "fullName": "Juan Dela Cruz",
  "fullNameLower": "juan dela cruz",
  "studentNumberNormalized": "2024123456",
  
  // Academic (unencrypted for filtering)
  "academicLevel": "COLLEGE",
  "course": "BSIT",
  "section": "4A",
  "yearLevel": 4,
  
  // Encrypted sensitive fields
  "first_name_enc": "<aes_encrypted>",
  "last_name_enc": "<aes_encrypted>",
  "dateOfBirth_enc": "<aes_encrypted>",
  "phoneNumber_enc": "<aes_encrypted>",
  
  // Medical (search index + encrypted detail)
  "bloodType": "O+",
  "allergies": "Penicillin",
  "medicalConditions": "Asthma",
  "bloodType_enc": "<aes_encrypted>",
  "allergies_enc": "<aes_encrypted>",
  "conditions_enc": "<aes_encrypted>",
  "medications_enc": "<aes_encrypted>",
  
  // Emergency contacts
  "emergencyContactName": "Maria Dela Cruz",
  "emergencyContactPhone": "09171234567",
  "emergencyContactRelation": "Mother",
  "emergencyContact2Name": "",
  "emergencyContact2Phone": "",
  
  // Security
  "enc_key": "<base64_aes_key>",
  "trusted_devices": ["device_id_1", "device_id_2"],
  
  // Consent
  "termsAccepted": true,
  "termsAcceptedAt": "2024-11-15T10:30:00Z",
  
  // Timestamps
  "createdAt": "2024-11-15T10:30:00Z",
  "updatedAt": "2024-11-20T14:22:00Z"
}
```

**Security Rules:**
```javascript
match /users/{userId} {
  // User can read own full record
  allow read: if request.auth.uid == userId;
  
  // User can update own profile (not role or accountStatus)
  allow update: if request.auth.uid == userId 
    && !request.resource.data.diff(resource.data).affectedKeys()
       .hasAny(['role', 'accountStatus', 'uid', 'enc_key']);
  
  // Guard can read limited fields
  allow get: if hasRole('GUARD') 
    && request.auth.uid != null;
  
  // Nurse can read including medical fields
  allow get: if hasRole('NURSE') 
    && request.auth.uid != null;
  
  // Super Admin can read (but audit required)
  allow get: if hasRole('SUPER_ADMIN');
}
```

#### **staff_profiles/** (Guard & Nurse Personnel)
```json
{
  "profileId": "guard_001",
  "stationType": "GUARD",
  "accountStatus": "active",
  
  // Identity
  "name": "Juan Security",
  "employeeId": "EMP-2024-001",
  "gender": "Male",
  "dateOfBirth": "1990-05-15",
  "phoneNumber": "09171234567",
  
  // Authentication
  "pinHash": "<bcrypt_hash>",
  "pinSalt": "<salt>",
  "attemptCount": 0,
  "lockoutUntil": null,
  
  // Active session
  "activeDeviceId": "device_abc123",
  "activeSessionToken": "session_uuid",
  "lastActivity": "2024-12-09T18:00:00Z",
  
  // Duty tracking
  "dutyStatus": "on_duty",
  "dutyStartedAt": "2024-12-09T08:00:00Z",
  
  // Audit
  "createdBy": "super_admin_uid",
  "approvedBy": "super_admin_uid",
  "createdAt": "2024-11-01T09:00:00Z",
  "approvedAt": "2024-11-01T10:00:00Z"
}
```

**Subcollection:** `staff_profiles/{profileId}/sessions/{sessionToken}`
```json
{
  "sessionToken": "uuid",
  "deviceId": "device_abc123",
  "deviceLabel": "Samsung Galaxy S21",
  "createdAt": "2024-12-09T08:00:00Z",
  "lastActivity": "2024-12-09T18:00:00Z",
  "status": "active",
  "revokedBy": null,
  "revokedAt": null
}
```

#### **incidents/** (SOS & Emergency Reports)
```json
{
  "incidentId": "INC-20241209-001",
  "status": "RESPONDING",
  
  // Reporter
  "reporterUid": "student_uid",
  "reporterType": "STUDENT",
  "reporterName": "Juan Dela Cruz",
  "reporterStudentNumber": "2024-123456",
  "isBystanderReport": false,
  
  // Incident details
  "incidentCategory": "MEDICAL_EMERGENCY",
  "campus": "STI Global City",
  "reportedFloor": "3rd Floor",
  "roomNumber": "Room 304",
  "locationDescription": "Near computer lab",
  "additionalNotes": "",
  
  // Assignment
  "assignedStation": "NURSE",
  "assignedStaffProfileId": "nurse_002",
  "assignedStaffName": "Maria Nurse",
  
  // Linked resources
  "conversationId": "conv_123",
  
  // Lifecycle timestamps (server-side only)
  "createdAt": "2024-12-09T14:30:00Z",
  "acknowledgedAt": "2024-12-09T14:30:45Z",
  "assignedAt": "2024-12-09T14:31:00Z",
  "respondingAt": "2024-12-09T14:32:00Z",
  "arrivedAt": "2024-12-09T14:35:00Z",
  "resolvedAt": null,
  
  // Resolution
  "resolutionCategory": null,
  "resolutionNotes": "",
  "referredToHospital": false,
  
  // Escalation
  "escalatedAt": null,
  "escalatedTo": null,
  
  // Archive
  "archived": false,
  "archivedAt": null
}
```

**Status Values (Canonical):**
- `PENDING` - Incident created, awaiting acknowledgment
- `ACKNOWLEDGED` - Staff has seen the incident
- `ASSIGNED` - Specific responder assigned
- `RESPONDING` - Responder en route
- `ON_SCENE` - Responder has arrived
- `RESOLVED` - Incident closed
- `CANCELLED` - Cancelled by reporter

**Subcollection:** `incidents/{incidentId}/events/{eventId}`
```json
{
  "eventId": "evt_001",
  "eventType": "STATUS_CHANGE",
  "fromStatus": "PENDING",
  "toStatus": "ACKNOWLEDGED",
  "performedBy": "guard_001",
  "performedByName": "Juan Security",
  "timestamp": "2024-12-09T14:30:45Z",
  "notes": ""
}
```

**Subcollection:** `incidents/{incidentId}/notes/{noteId}`
```json
{
  "noteId": "note_001",
  "noteType": "CLINICAL" | "OPERATIONAL",
  "authorProfileId": "nurse_002",
  "authorName": "Maria Nurse",
  "content": "Patient stable, minor cut bandaged",
  "createdAt": "2024-12-09T14:36:00Z"
}
```

**Security Rules:**
```javascript
match /incidents/{incidentId} {
  // Student can read own incidents
  allow read: if resource.data.reporterUid == request.auth.uid;
  
  // Guard/Nurse can read assigned or unassigned incidents
  allow read: if hasRole('GUARD') || hasRole('NURSE');
  
  // Student can create (with validation)
  allow create: if request.auth.uid != null 
    && request.resource.data.reporterUid == request.auth.uid
    && request.resource.data.status == 'PENDING';
  
  // Staff can update status (not rewrite history)
  allow update: if (hasRole('GUARD') || hasRole('NURSE'))
    && onlyUpdatesFields(['status', 'assignedStaffProfileId', 
                           'assignedStaffName', 'acknowledgedAt', 
                           'respondingAt', 'arrivedAt']);
  
  // Super Admin oversight
  allow read, update: if hasRole('SUPER_ADMIN');
}
```

#### **conversations/** (Emergency Messaging)
```json
{
  "conversationId": "conv_123",
  "conversationType": "STUDENT_TO_NURSE",
  
  // Participants
  "studentUid": "student_uid",
  "studentName": "Juan Dela Cruz",
  "stationType": "NURSE",
  "assignedStaffProfileId": "nurse_002",
  
  // Status
  "status": "active",
  "linkedIncidentId": "INC-20241209-001",
  
  // Metadata
  "lastMessageAt": "2024-12-09T14:33:00Z",
  "unreadByStudent": 0,
  "unreadByStaff": 2,
  
  // Timestamps
  "createdAt": "2024-12-09T14:30:00Z",
  "closedAt": null
}
```

**Subcollection:** `conversations/{conversationId}/messages/{messageId}`
```json
{
  "messageId": "msg_001",
  "senderId": "student_uid",
  "senderRole": "STUDENT",
  "senderName": "Juan Dela Cruz",
  "content": "I need help at 3rd floor computer lab",
  "floorLocation": "3rd Floor",
  "timestamp": "2024-12-09T14:30:15Z",
  "deliveryStatus": "delivered",
  "readByRecipient": false
}
```

#### **clinic_status/**
```json
{
  "statusId": "current",
  "status": "AVAILABLE",
  "statusMessage": "",
  "lastUpdatedBy": "nurse_002",
  "lastUpdatedByName": "Maria Nurse",
  "updatedAt": "2024-12-09T08:00:00Z"
}
```

#### **pin_reset_requests/**
```json
{
  "requestId": "req_001",
  "profileId": "guard_001",
  "employeeId": "EMP-2024-001",
  "staffName": "Juan Security",
  "stationType": "GUARD",
  "requestStatus": "pending",
  "requestedAt": "2024-12-09T10:00:00Z",
  "approvedBy": null,
  "approvedAt": null,
  "rejectedReason": ""
}
```

#### **audit_logs/**
```json
{
  "logId": "log_001",
  "eventType": "STAFF_PIN_RESET",
  "actorUid": "super_admin_uid",
  "actorRole": "SUPER_ADMIN",
  "actorName": "Admin User",
  "targetResourceType": "STAFF_PROFILE",
  "targetResourceId": "guard_001",
  "action": "PIN_RESET_APPROVED",
  "outcome": "success",
  "ipAddress": "192.168.1.100",
  "timestamp": "2024-12-09T10:05:00Z",
  "metadata": {
    "requestId": "req_001"
  }
}
```

---

## 4. NAVIGATION ARCHITECTURE

### 4.1 Current Issues
- ✅ Student navigation works via MainAppScaffold
- ❌ Guard/Nurse share same AdminMainScaffold (needs separate concerns)
- ❌ Super Admin has only 2-tab interface (needs expansion)
- ❌ Emergency chat not connected to Student navigation
- ❌ Some shortcuts have empty onClick handlers

### 4.2 Target Navigation Structure

#### Student Navigation (MainAppScaffold)
```
Bottom Navigation:
├── Home (dashboard with SOS button, clinic status, shortcuts)
├── First Aid (modules list)
├── Hospitals (directory + interactive maps)
├── Speed Dial (emergency contacts)
└── Profile (account settings)

Floating Action Button: SOS

Standalone Screens (not in nav):
├── Check Warning Signs
├── Student Look-Up
├── Emergency Chat
└── SOS Overlay
```

#### Guard Navigation (GuardMainScaffold)
```
Bottom Navigation:
├── Home (duty status, active incidents, quick actions)
├── Activity (incident feed with filters)
├── Messages (student emergency communications)
├── Hospitals (reference)
├── Look-Up (student search - limited access)
└── Profile (staff profile, switch profile, logout)
```

#### Nurse Navigation (NurseMainScaffold)
```
Bottom Navigation:
├── Home (clinic status, active incidents, medical overview)
├── Activity (medical incident feed)
├── Messages (student communications hub)
├── Look-Up (student medical search - authorized)
├── Hospitals (reference)
└── Profile (staff profile, clinic settings, switch profile)
```

#### Super Admin Navigation (Expandable NavDrawer or Tabs)
```
Drawer/Tab Navigation:
├── Overview (institutional dashboard with stats)
├── Incidents (campus-wide incident oversight)
├── Personnel (staff directory, enrollment, sessions)
├── Students (account management)
├── Management
│   ├── PIN Resets
│   ├── Station Settings
│   ├── Duty Management
│   ├── Emergency Directory
│   └── Campus Config
├── Audit Logs
├── Reports
└── Profile (admin account settings)
```

---

## 5. EMERGENCY INCIDENT LIFECYCLE

### 5.1 State Machine
```
        [STUDENT ACTIVATES SOS]
                  │
                  ▼
            ┌───────────┐
            │  PENDING  │◄─────────────┐
            └───────────┘              │
                  │                    │
      ┌───────────┴───────────┐       │
      │                       │       │
      ▼                       ▼       │
 [Guard/Nurse          [Student       │
  Acknowledges]         Cancels]      │
      │                       │       │
      ▼                       ▼       │
┌──────────────┐      ┌───────────┐  │
│ ACKNOWLEDGED │      │ CANCELLED │  │
└──────────────┘      └───────────┘  │
      │                               │
      ▼                               │
[Staff Accepts Assignment]            │
      │                               │
      ▼                               │
┌───────────┐                         │
│ ASSIGNED  │─────[Reassign]──────────┘
└───────────┘
      │
      ▼
[Responder Marks Responding]
      │
      ▼
┌────────────┐
│ RESPONDING │
└────────────┘
      │
      ▼
[Responder Marks Arrival]
      │
      ▼
┌───────────┐
│ ON_SCENE  │
└───────────┘
      │
      ▼
[Responder Completes Documentation]
      │
      ▼
┌───────────┐
│ RESOLVED  │
└───────────┘
      │
      ▼
[After 180 days]
      │
      ▼
┌───────────┐
│ ARCHIVED  │
└───────────┘
```

### 5.2 Status Transition Rules

| From | To | Allowed By | Conditions |
|------|----|-----------|-----------  |
| PENDING | ACKNOWLEDGED | Guard/Nurse | First response |
| PENDING | CANCELLED | Student | Within reasonable time |
| ACKNOWLEDGED | ASSIGNED | Guard/Nurse | Accept assignment |
| ASSIGNED | RESPONDING | Assigned Staff | Acknowledge departure |
| RESPONDING | ON_SCENE | Assigned Staff | Mark arrival |
| ON_SCENE | RESOLVED | Assigned Staff | Complete documentation |
| ASSIGNED | ASSIGNED | Super Admin | Reassignment |
| Any (except RESOLVED) | CANCELLED | Student/Staff | With authorization |

### 5.3 Notification Flow
```
1. Student activates SOS
   └─> Firestore writes incident with status=PENDING
       └─> Firestore triggers onCreate listener
           └─> FCM notification to all Guard/Nurse devices
               (via Cloud Function or listener service)
               
2. Guard/Nurse acknowledges
   └─> Firestore updates status=ACKNOWLEDGED
       └─> Real-time listener updates Student's incident screen
       
3. Staff accepts assignment
   └─> Firestore updates assignedStaffProfileId, status=ASSIGNED
       └─> Student sees "Juan Security is responding"
       
4. Status changes (RESPONDING, ON_SCENE, RESOLVED)
   └─> Real-time updates to all authorized parties
```

---

## 6. NOTIFICATION ARCHITECTURE

### 6.1 Current State
- README claims StationAlertForegroundService exists
- Needs verification if actually implemented
- Must handle: app foreground, background, terminated states

### 6.2 Target Architecture

#### Option A: Firebase Cloud Messaging (Recommended)
```
Firebase Cloud Function (onCreate trigger on incidents/)
   ↓
Checks incident.assignedStation (GUARD | NURSE)
   ↓
Queries staff_profiles where stationType matches & dutyStatus='on_duty'
   ↓
Gets FCM tokens from active sessions
   ↓
Sends high-priority FCM notification with:
   - title: "Emergency SOS Alert"
   - body: "Student needs help at 3rd Floor"
   - data: { incidentId, studentName, floor, category }
   - sound: "emergency_alert.mp3"
   - priority: "high"
   - notification channel: "EMERGENCY_ALERTS"
```

#### Option B: Local Foreground Service (Fallback)
```kotlin
class StationAlertService : Service() {
    private val incidentsRef = FirebaseFirestore.getInstance()
        .collection("incidents")
    
    private var listener: ListenerRegistration? = null
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // Create notification channel
        createNotificationChannel()
        
        // Start foreground
        startForeground(NOTIFICATION_ID, buildForegroundNotification())
        
        // Listen for new incidents
        val stationType = SessionManager.getStationType()
        listener = incidentsRef
            .whereEqualTo("status", "PENDING")
            .whereEqualTo("assignedStation", stationType)
            .addSnapshotListener { snapshot, error ->
                snapshot?.documentChanges?.forEach { change ->
                    if (change.type == DocumentChange.Type.ADDED) {
                        playAlertSound()
                        showIncidentNotification(change.document)
                    }
                }
            }
        
        return START_STICKY
    }
    
    private fun playAlertSound() {
        val audioManager = getSystemService(AUDIO_SERVICE) as AudioManager
        audioManager.setStreamVolume(
            AudioManager.STREAM_ALARM,
            audioManager.getStreamMaxVolume(AudioManager.STREAM_ALARM),
            0
        )
        // Play alarm sound
    }
}
```

### 6.3 Android Notification Channels
```kotlin
object NotificationChannels {
    const val EMERGENCY_ALERTS = "emergency_alerts"
    const val INCIDENT_UPDATES = "incident_updates"
    const val MESSAGES = "emergency_messages"
    const val SYSTEM = "system_notifications"
    
    fun createChannels(context: Context) {
        val notificationManager = context.getSystemService(NotificationManager::class.java)
        
        // Emergency Alerts - Highest priority, bypass DND
        val emergencyChannel = NotificationChannel(
            EMERGENCY_ALERTS,
            "Emergency Alerts",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Critical campus emergency notifications"
            enableVibration(true)
            enableLights(true)
            setBypassDnd(true)
            setSound(
                Uri.parse("android.resource://${context.packageName}/raw/emergency_alert"),
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .build()
            )
        }
        
        notificationManager.createNotificationChannel(emergencyChannel)
        // ... create other channels
    }
}
```

---

## 7. ERROR HANDLING STRATEGY

### 7.1 Error Categories
1. **Network Errors:** Offline, timeout, connection refused
2. **Authentication Errors:** Invalid credentials, session expired, device not trusted
3. **Authorization Errors:** Permission denied (Firestore rules)
4. **Validation Errors:** Invalid input, missing required fields
5. **Conflict Errors:** Duplicate submission, device already claimed
6. **System Errors:** Unexpected exceptions, database errors

### 7.2 ViewModel Error State Pattern
```kotlin
sealed class UiState<out T> {
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(
        val message: String,
        val type: ErrorType,
        val retryAction: (() -> Unit)? = null
    ) : UiState<Nothing>()
}

enum class ErrorType {
    NETWORK,
    AUTHENTICATION,
    AUTHORIZATION,
    VALIDATION,
    CONFLICT,
    SYSTEM
}

// Usage in ViewModel
private val _incidentsState = MutableStateFlow<UiState<List<Incident>>>(UiState.Loading)
val incidentsState = _incidentsState.asStateFlow()

fun loadIncidents() {
    viewModelScope.launch {
        _incidentsState.value = UiState.Loading
        try {
            val incidents = incidentRepository.getActiveIncidents()
            _incidentsState.value = UiState.Success(incidents)
        } catch (e: FirebaseFirestoreException) {
            _incidentsState.value = when (e.code) {
                FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                    UiState.Error(
                        "You don't have permission to view incidents",
                        ErrorType.AUTHORIZATION
                    )
                FirebaseFirestoreException.Code.UNAVAILABLE ->
                    UiState.Error(
                        "Cannot connect to server. Check your internet connection.",
                        ErrorType.NETWORK,
                        retryAction = { loadIncidents() }
                    )
                else ->
                    UiState.Error(
                        "Failed to load incidents: ${e.message}",
                        ErrorType.SYSTEM
                    )
            }
        }
    }
}
```

### 7.3 Composable Error Display
```kotlin
@Composable
fun <T> UiStateHandler(
    uiState: UiState<T>,
    onRetry: (() -> Unit)? = null,
    content: @Composable (T) -> Unit
) {
    when (uiState) {
        is UiState.Loading -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        is UiState.Success -> {
            content(uiState.data)
        }
        is UiState.Error -> {
            ErrorScreen(
                message = uiState.message,
                errorType = uiState.type,
                onRetry = uiState.retryAction ?: onRetry
            )
        }
    }
}
```

---

## 8. OFFLINE CAPABILITY

### 8.1 Firestore Offline Persistence
```kotlin
// In Application.onCreate()
FirebaseFirestore.getInstance().apply {
    firestoreSettings = firestoreSettings.toBuilder()
        .setPersistenceEnabled(true)
        .setCacheSizeBytes(FirebaseFirestoreSettings.CACHE_SIZE_UNLIMITED)
        .build()
}
```

### 8.2 Content Availability Matrix

| Feature | Offline Available | Notes |
|---------|------------------|-------|
| First-Aid Modules | ✓ Full | Bundled in APK |
| Hospital Directory | ✓ Full | Cached from Firestore |
| Warning Signs | ✓ Full | Bundled in APK |
| Student Profile | ✓ Read-only | Last cached version |
| SOS Activation | ⚠️ Partial | Local alarm works; remote submit queued |
| Emergency Messaging | ⚠️ Partial | Outgoing queued; incoming not received |
| Incident Status | ⚠️ Partial | Last cached status; updates not received |
| Staff Lookup | ✗ No | Requires live query |
| Admin Dashboard | ✗ No | Requires live stats |

### 8.3 Offline Indicators
```kotlin
@Composable
fun ConnectivityBanner() {
    val isOnline by connectivityObserver.observe().collectAsState(initial = true)
    
    AnimatedVisibility(
        visible = !isOnline,
        enter = slideInVertically(),
        exit = slideOutVertically()
    ) {
        Surface(
            color = MaterialTheme.colorScheme.errorContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Default.CloudOff, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Offline - Some features unavailable")
            }
        }
    }
}
```

---

## 9. TESTING STRATEGY

### 9.1 Unit Tests
- **ViewModels:** State transitions, error handling
- **Repositories:** Data transformation, caching logic
- **Utilities:** Encryption, validation, formatters

### 9.2 Integration Tests
- **Firebase Emulator Suite:** Firestore security rules, Cloud Functions
- **End-to-End Flows:** Registration → OTP → Dashboard

### 9.3 UI Tests (Compose)
- **Screen Rendering:** Empty states, error states, loading states
- **User Interactions:** Button clicks, form submission
- **Navigation:** Screen transitions, back stack

### 9.4 Manual Test Cases (Device)
1. **Student SOS Flow:** Activate → Cancel → Re-activate → Submit → Receive updates
2. **Multi-Device:** Student SOS on Device A → Guard notification on Device B
3. **Session Management:** Staff login → Force session on Device B → Device A kicked
4. **Offline:** Disconnect → Browse first-aid → Reconnect → SOS queued submission
5. **Role Permissions:** Guard attempts student medical lookup (should fail)

---

## 10. DEPLOYMENT ARCHITECTURE

### 10.1 Development Environment
```
┌────────────────────────────────────────────────────┐
│  Developer Workstation                             │
│  - Android Studio                                  │
│  - Firebase Emulator Suite                         │
│  - Local Ktor backend (optional)                   │
└────────────────────────────────────────────────────┘
         │
         ▼
┌────────────────────────────────────────────────────┐
│  Firebase Project (Dev)                            │
│  - Authentication (Test accounts)                  │
│  - Firestore (Dev database)                        │
│  - Cloud Functions (Dev)                           │
└────────────────────────────────────────────────────┘
```

### 10.2 Capstone Demo Environment
```
┌────────────────────────────────────────────────────┐
│  Demo Devices (4 minimum)                          │
│  - Student (Android Phone/Tablet)                 │
│  - Guard (Android Tablet)                          │
│  - Nurse (Android Tablet)                          │
│  - Super Admin (Android Tablet / Laptop Browser)   │
└────────────────────────────────────────────────────┘
         │
         ▼
┌────────────────────────────────────────────────────┐
│  Firebase Project (Demo)                           │
│  - Synthetic test data                             │
│  - Demo accounts (documented passwords)            │
│  - Limited FCM quota                               │
└────────────────────────────────────────────────────┘
```

### 10.3 Production (Future)
```
┌────────────────────────────────────────────────────┐
│  Campus Deployment                                 │
│  - Student devices (BYOD)                          │
│  - Guard Station (Dedicated tablet)                │
│  - Nurse Station (Dedicated tablet)                │
│  - Admin Workstation (Web/Desktop)                 │
└────────────────────────────────────────────────────┘
         │
         ▼
┌────────────────────────────────────────────────────┐
│  Firebase Project (Production)                     │
│  - Real student data (encrypted)                   │
│  - Verified staff accounts                         │
│  - Cloud Functions (production rules)              │
│  - Backup strategy                                 │
│  - Monitoring & alerting                           │
└────────────────────────────────────────────────────┘
         │
         ▼
┌────────────────────────────────────────────────────┐
│  Optional Backend Services                         │
│  - Ktor (PIN verification, role management)        │
│  - PostgreSQL (audit log archive)                  │
│  - Monitoring (Prometheus, Grafana)                │
└────────────────────────────────────────────────────┘
```

---

## 11. SECURITY CONSIDERATIONS

### 11.1 Data Encryption
- **At Rest:** Sensitive fields encrypted with AES-256-GCM
- **In Transit:** TLS 1.2+ for all network communication
- **Key Management:** Per-user keys stored in Firestore (Phase 1); Android Keystore (Phase 2)

### 11.2 Authentication Security
- **Password Policy:** Minimum 8 characters, Firebase Auth validation
- **OTP:** 6-digit code, 10-minute expiration, EmailJS delivery
- **Device Trust:** Android_ID as device identifier, trusted_devices list
- **Session Timeout:** 7-day inactivity (configurable)
- **PIN Security:** 4-digit bcrypt hash, progressive lockout

### 11.3 Authorization Layers
1. **Client-Side:** Navigation guards, UI hiding (convenience only)
2. **Firestore Rules:** Primary enforcement, role-based queries
3. **Cloud Functions (Optional):** Sensitive operations (PIN reset, role assignment)

### 11.4 Input Validation
```kotlin
object ValidationRules {
    fun validateEmail(email: String): ValidationResult {
        return when {
            email.isBlank() -> ValidationResult.Error("Email is required")
            !email.matches(Regex(".+@.+\\..+")) -> 
                ValidationResult.Error("Invalid email format")
            !email.endsWith("@sticollege.edu.ph") -> 
                ValidationResult.Error("Must use STI College email")
            else -> ValidationResult.Valid
        }
    }
    
    fun validateStudentNumber(number: String): ValidationResult {
        return when {
            number.isBlank() -> ValidationResult.Error("Student number is required")
            !number.matches(Regex("\\d{4}-\\d{6}")) ->
                ValidationResult.Error("Format: YYYY-NNNNNN (e.g., 2024-123456)")
            else -> ValidationResult.Valid
        }
    }
    
    fun validatePhilippinePhone(phone: String): ValidationResult {
        val normalized = phone.replace(Regex("[\\s-()]"), "")
        return when {
            normalized.matches(Regex("^09\\d{9}$")) -> ValidationResult.Valid
            normalized.matches(Regex("^\\+639\\d{9}$")) -> ValidationResult.Valid
            else -> ValidationResult.Error("Invalid Philippine mobile number")
        }
    }
}
```

### 11.5 Rate Limiting
- **OTP Requests:** Max 3 per 10 minutes per email
- **Login Attempts:** Max 5 per 15 minutes per IP
- **PIN Attempts:** Progressive lockout (enforced server-side)
- **Student Lookup:** Max 10 queries per minute per user

---

## 12. PERFORMANCE OPTIMIZATION

### 12.1 Firestore Queries
```kotlin
// ❌ Bad: Fetch all, filter client-side
db.collection("incidents")
    .get()
    .addOnSuccessListener { snapshot ->
        val active = snapshot.documents.filter { it.getString("status") == "PENDING" }
    }

// ✓ Good: Server-side filtering with index
db.collection("incidents")
    .whereEqualTo("status", "PENDING")
    .whereEqualTo("campus", "STI Global City")
    .orderBy("createdAt", Query.Direction.DESCENDING)
    .limit(20)
    .get()

// Required composite index:
// Collection: incidents
// Fields: status (Ascending), campus (Ascending), createdAt (Descending)
```

### 12.2 Pagination
```kotlin
class IncidentRepository {
    private var lastVisible: DocumentSnapshot? = null
    
    suspend fun getIncidentsPage(pageSize: Int = 20): List<Incident> {
        val query = db.collection("incidents")
            .whereEqualTo("status", "PENDING")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(pageSize.toLong())
        
        val finalQuery = lastVisible?.let { query.startAfter(it) } ?: query
        
        return finalQuery.get().await().let { snapshot ->
            lastVisible = snapshot.documents.lastOrNull()
            snapshot.documents.mapNotNull { it.toObject<Incident>() }
        }
    }
}
```

### 12.3 Image Loading
```kotlin
// Use Coil for efficient image loading
@Composable
fun StepIllustration(resourceId: Int) {
    AsyncImage(
        model = ImageRequest.Builder(LocalContext.current)
            .data(resourceId)
            .crossfade(true)
            .memoryCachePolicy(CachePolicy.ENABLED)
            .diskCachePolicy(CachePolicy.ENABLED)
            .build(),
        contentDescription = null,
        modifier = Modifier.size(200.dp)
    )
}
```

---

## 13. ACCESSIBILITY

### 13.1 Semantic Content Descriptions
```kotlin
Icon(
    Icons.Default.LocalHospital,
    contentDescription = stringResource(R.string.cd_hospital_icon),
    tint = MaterialTheme.colorScheme.primary
)

Button(
    onClick = { activateSOS() },
    modifier = Modifier.semantics {
        contentDescription = "Emergency SOS Button. Activates campus emergency alert."
        role = Role.Button
    }
) {
    Text("SOS")
}
```

### 13.2 Text-to-Speech
```kotlin
class FirstAidTtsManager(private val context: Context) {
    private val tts = TextToSpeech(context) { status ->
        if (status == TextToSpeech.SUCCESS) {
            tts.language = Locale.US
            tts.setSpeechRate(1.0f)
        }
    }
    
    fun speakStep(text: String) {
        tts.speak(text, TextToSpeech.QUEUE_ADD, null, "step_${System.currentTimeMillis()}")
    }
    
    fun setSpeechRate(rate: Float) {
        tts.setSpeechRate(rate.coerceIn(0.5f, 2.0f))
    }
    
    fun pause() {
        tts.stop()
    }
    
    fun shutdown() {
        tts.shutdown()
    }
}
```

### 13.3 Contrast & Color
- **WCAG AA Minimum:** 4.5:1 for normal text, 3:1 for large text
- **Emergency Red:** Use with text label, not color alone
- **Clinic Status:** Green/Red with icon + text ("Available" / "Unavailable")

---

## 14. LOCALIZATION

### 14.1 String Resources Structure
```
res/
├── values/
│   └── strings.xml           (English - default)
├── values-fil/
│   └── strings.xml           (Filipino/Tagalog)
└── values-fil-rPH/
    └── strings.xml           (Filipino - Philippines region)
```

### 14.2 Dynamic String Selection
```kotlin
@Composable
fun LocalizedIncidentStatus(status: String): String {
    return when (status) {
        "PENDING" -> stringResource(R.string.incident_status_pending)
        "ACKNOWLEDGED" -> stringResource(R.string.incident_status_acknowledged)
        "RESPONDING" -> stringResource(R.string.incident_status_responding)
        "ON_SCENE" -> stringResource(R.string.incident_status_on_scene)
        "RESOLVED" -> stringResource(R.string.incident_status_resolved)
        else -> status
    }
}
```

### 14.3 First-Aid Content
```kotlin
data class FirstAidModule(
    val id: String,
    val titleEn: String,
    val titleTl: String,
    val stepsEn: List<String>,
    val stepsTl: List<String>,
    val illustrationResIds: List<Int>
)

@Composable
fun getLocalizedSteps(module: FirstAidModule): List<String> {
    val language = LocalConfiguration.current.locales[0].language
    return if (language == "fil" || language == "tl") {
        module.stepsTl
    } else {
        module.stepsEn
    }
}
```

---

## 15. MONITORING & ANALYTICS (Future)

### 15.1 Firebase Analytics Events
```kotlin
object AnalyticsEvents {
    // Emergency Events
    const val SOS_ACTIVATED = "sos_activated"
    const val SOS_CANCELLED = "sos_cancelled"
    const val INCIDENT_ACKNOWLEDGED = "incident_acknowledged"
    const val INCIDENT_RESOLVED = "incident_resolved"
    
    // Feature Usage
    const val FIRST_AID_VIEWED = "first_aid_viewed"
    const val WARNING_SIGNS_CHECKED = "warning_signs_checked"
    const val HOSPITAL_DIRECTIONS_REQUESTED = "hospital_directions"
    
    // Authentication
    const val USER_REGISTERED = "user_registered"
    const val USER_LOGIN = "user_login"
    const val STAFF_PIN_ATTEMPT = "staff_pin_attempt"
}

// Usage
FirebaseAnalytics.getInstance(context).logEvent(AnalyticsEvents.SOS_ACTIVATED) {
    param("campus", "STI Global City")
    param("floor", "3rd Floor")
    param("time_of_day", "afternoon")
}
```

### 15.2 Crash Reporting
- **Firebase Crashlytics:** Automatic crash reporting
- **Custom Keys:** User role, campus, incident context
- **Non-Fatal Logging:** Log key errors without crashing

---

## 16. MIGRATION STRATEGY

### 16.1 Existing Data Migration

**Problem:** Current branch may have incidents with status="ACTIVE" instead of canonical statuses.

**Solution:**
```kotlin
suspend fun migrateIncidentStatuses() {
    val batch = db.batch()
    
    db.collection("incidents")
        .whereEqualTo("status", "ACTIVE")
        .get()
        .await()
        .documents
        .forEach { doc ->
            batch.update(doc.reference, mapOf(
                "status" to "PENDING",
                "migratedAt" to FieldValue.serverTimestamp()
            ))
        }
    
    batch.commit().await()
}
```

### 16.2 Schema Versioning
```kotlin
// Add schemaVersion field to key documents
{
  "schemaVersion": 2,
  "incidentId": "INC-20241209-001",
  // ... other fields
}

// Handle legacy documents
fun parseIncident(doc: DocumentSnapshot): Incident {
    val version = doc.getLong("schemaVersion") ?: 1
    return when (version.toInt()) {
        1 -> parseV1Incident(doc)
        2 -> parseV2Incident(doc)
        else -> throw IllegalStateException("Unknown schema version: $version")
    }
}
```

---

## 17. NEXT STEPS

1. ✅ **Requirements Document** - Completed
2. ✅ **Technical Design Document** - Completed
3. ⏭️ **Implementation Task Breakdown** - Next
4. ⏭️ **Phase 1 Implementation** - Security & Data Architecture
5. ⏭️ **Phase 2 Implementation** - Emergency Response Integration
6. ⏭️ **Phase 3 Implementation** - Guard & Nurse Completion
7. ⏭️ **Phase 4 Implementation** - Super Admin Expansion
8. ⏭️ **Phase 5 Implementation** - Student Experience Polish
9. ⏭️ **Phase 6 Implementation** - UI/UX Consistency
10. ⏭️ **Phase 7 Testing** - Comprehensive validation
11. ⏭️ **Phase 8 Documentation** - Final deliverables

---

**Document Status:** APPROVED FOR IMPLEMENTATION  
**Next Phase:** Implementation Task Breakdown
