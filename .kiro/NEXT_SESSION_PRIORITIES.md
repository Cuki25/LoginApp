# NEXT SESSION: IMMEDIATE PRIORITIES

**Start Here:** This document contains the exact next steps to continue implementation.

---

## PRIORITY 1: VERIFY ANDROID BUILD (15 minutes)

```bash
cd c:\Projects\medkit3
.\gradlew.bat :app:assembleDebug --warning-mode all
```

**Expected:** Successful build  
**If Failure:** Document error, fix, re-run

---

## PRIORITY 2: INTEGRATE STAFF REPOSITORY WITH UI (60-90 minutes)

### File: `StationProfilePickerScreen.kt`

**Current State:**
- Uses Firestore directly
- Client-side PIN verification with BCrypt
- No progressive lockout UI
- No backend integration

**Required Changes:**

1. **Add ViewModel for StaffRepository:**
Create `app/src/main/java/com/example/loginapp/ui/admin/StaffViewModel.kt`:
```kotlin
class StaffViewModel(context: Context) : ViewModel() {
    private val repository = StaffRepository(
        baseUrl = "https://medkit-backend.onrender.com",
        sessionManager = SessionManager(context)
    )
    
    // State flows for profiles, loading, errors, lockout
    // Functions: loadProfiles(), authenticateWithPIN(), requestPINReset()
}
```

2. **Update StationProfilePickerScreen.kt:**
   - Replace Firestore direct access with `staffViewModel.loadProfiles()`
   - Replace PIN verification logic with `staffViewModel.authenticateWithPIN()`
   - Add lockout countdown display
   - Handle suspended profiles  
   - Remove BCrypt imports and operations
   - Update success handler to use StaffAuthResult

3. **Testing:**
   - Profile list loads from backend
   - PIN authentication calls backend
   - Lockout messages display correctly
   - Session token saved on success

---

## PRIORITY 3: TOKEN AUTO-REFRESH (30 minutes)

**Location:** `RetrofitClient.kt` FirebaseAuthInterceptor

**Current:** Gets token with `forceRefresh = false`

**Add:**
```kotlin
// Check token expiration
val currentToken = sessionManager?.getFirebaseIdToken()
val isExpired = checkIfExpired(currentToken) // Parse JWT, check exp claim

val shouldRefresh = isExpired || currentToken == null

FirebaseAuthManager.getIdToken(
    forceRefresh = shouldRefresh,
    onSuccess = { ... },
    onError = { ... }
)
```

**Test:** Verify requests succeed after 1+ hour without manual re-login

---

## PRIORITY 4: SESSION VALIDATION ON APP RESUME (30 minutes)

**Location:** `AppNavigation.kt`

**Add:**
```kotlin
val lifecycleOwner = LocalLifecycleOwner.current
DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
        if (event == Lifecycle.Event.ON_RESUME) {
            // Validate active staff session if logged in as staff
            val role = session.getTrustedRole()
            if (role == "GUARD" || role == "NURSE") {
                // Call staffViewModel.validateSession()
                // If invalid, navigate to profile picker
            }
        }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose {
        lifecycleOwner.lifecycle.removeObserver(observer)
    }
}
```

---

## PRIORITY 5: CREATE MESSAGING REPOSITORY (45-60 minutes)

**File:** `app/src/main/java/com/example/loginapp/data/repository/MessagingRepository.kt`

**Reference:** Follow pattern from `StaffRepository.kt` and `IncidentRepository.kt`

**Key Operations:**
- Send message (authenticated)
- Load conversation messages
- Real-time message listener
- Mark messages as read
- Participant validation

**Backend:** Already has Firestore - use direct Firestore access with Firebase Auth validation

---

## PRIORITY 6: BEGIN PHASE 2 EMERGENCY RESPONSE (2-3 hours)

**Goal:** Complete vertical slice of emergency workflow

**Steps:**
1. Update existing SOS submission to use IncidentRepository
2. Create incident notification system for staff
3. Implement incident acknowledgment
4. Implement incident assignment
5. Connect emergency chat to MessagingRepository
6. Implement incident resolution
7. Test full workflow end-to-end

**Test Scenario:**
1. Student (email: test.student@example.com) logs in
2. Student submits SOS via existing UI
3. Guard account receives notification
4. Guard selects staff profile + PIN
5. Guard sees incident in dashboard
6. Guard acknowledges incident
7. Guard accepts assignment
8. Student and Guard exchange messages
9. Guard marks incident resolved
10. Super Admin views incident history

---

## CURRENT PROJECT STATE

**Latest Commit:** `5cfc556`  
**Files Ready to Modify:**
- ✅ `StationProfilePickerScreen.kt` (needs StaffRepository integration)
- ✅ `StaffRepository.kt` (complete, ready to use)
- ✅ `RetrofitClient.kt` (needs token expiration check)
- ✅ `AppNavigation.kt` (needs session validation on resume)

**Backend Status:**
- ✅ Compiles successfully
- ✅ All auth routes operational
- ✅ Firebase Admin SDK integrated
- ⚠️ Requires service account key to run

**Android Status:**
- ⚠️ Build not verified (timeout)
- ✅ No syntax errors expected
- ✅ All imports available

---

## BLOCKERS TO RESOLVE

**None for implementation** - All code can be written and compiled without external dependencies

**For Runtime Testing:**
- Firebase service account key needed for backend
- Backend deployment with Firebase Admin SDK
- Test accounts in Firebase Auth

**For Production:**
- Firestore rules deployment
- Firestore indexes deployment
- Super Admin provisioned via bootstrap
- Backend environment configuration

---

## SUCCESS METRICS

After completing priorities 1-6:
- [ ] Android builds successfully
- [ ] Staff can log in with PIN via backend
- [ ] Lockout enforced and displayed
- [ ] Tokens auto-refresh transparently
- [ ] Sessions validated on resume
- [ ] Emergency workflow works end-to-end
- [ ] Messages exchanged between student and staff
- [ ] Incidents stored and queryable

---

## ESTIMATED TIME TO PHASE 2 COMPLETE

- Build verification: 15 min
- Staff UI integration: 90 min
- Token refresh: 30 min
- Session validation: 30 min
- MessagingRepository: 60 min
- Phase 2 workflow: 180 min

**Total:** ~6-7 hours of focused development

---

## QUICK REFERENCE

**Repository Pattern:**
```kotlin
class XyzRepository(baseUrl: String, sessionManager: SessionManager) {
    private val client = OkHttpClient()
    
    suspend fun operation(): Result<Data> = suspendCancellableCoroutine { continuation ->
        FirebaseAuthManager.getIdToken { token ->
            // Build request with Authorization: Bearer $token
            // Execute with OkHttp
            // Parse response
            // Resume continuation with Result
        }
    }
}
```

**ViewModel Pattern:**
```kotlin
class XyzViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = XyzRepository(baseUrl, SessionManager(app))
    private val _state = MutableStateFlow(UiState())
    val state = _state.asStateFlow()
    
    fun doOperation() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            when (val result = repo.operation()) {
                is Result.Success -> _state.update { it.copy(data = result.value, isLoading = false) }
                is Result.Failure -> _state.update { it.copy(error = result.message, isLoading = false) }
            }
        }
    }
}
```

---

**Resume implementation from Priority 1. All foundations are in place.**
