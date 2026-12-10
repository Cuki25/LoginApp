package com.example.loginapp.ui.auth

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.loginapp.FirebaseAuthManager
import com.example.loginapp.data.AuthRepository
import com.example.loginapp.data.AuthResult
import com.example.loginapp.data.AuthSuccessData
import com.example.loginapp.data.EmailJsOtpService
import com.example.loginapp.data.RoleConfig
import com.example.loginapp.data.SessionManager
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

// ── UI State ──────────────────────────────────────────────────────────────────

data class AuthUiState(
    val isLoading:    Boolean = false,
    val errorMessage: String? = null,
    val authSuccess:  AuthSuccessData? = null,
    val otpSent:      Boolean = false,
    val otpVerified:  Boolean = false,
    val pendingEmail: String  = "",

    // ── New-device verification ───────────────────────────────────────────────
    /** true when login succeeds but device_id is not in trusted_devices. */
    val needsDeviceVerification: Boolean = false,
    val pendingUid:              String  = "",

    // ── Role-based routing (for hardcoded roles) ──────────────────────────────
    val userRole:                RoleConfig.UserRole? = null,
    val needsStationProfilePicker: Boolean = false,

    // ── Forgot password ───────────────────────────────────────────────────────
    /** true while the reset-password email is being dispatched. */
    val resetLoading:  Boolean = false,
    /** null = idle, non-null = success message to display. */
    val resetSentTo:   String? = null,
    val resetError:    String? = null
)

class AuthViewModel(app: Application) : AndroidViewModel(app) {

    private val repo     = AuthRepository()
    private val session  = SessionManager(app)
    private val deviceId = FirebaseAuthManager.getDeviceId(app)

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    // ── Login ─────────────────────────────────────────────────────────────────

    fun login(email: String, password: String) {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        
        // Resolve user role from email
        val userRole = RoleConfig.resolveRoleForEmail(email)
        
        viewModelScope.launch {
            // Check if this is a hardcoded staff role (bypasses OTP)
            if (userRole == RoleConfig.UserRole.GUARD || 
                userRole == RoleConfig.UserRole.NURSE || 
                userRole == RoleConfig.UserRole.SUPER_ADMIN) {
                
                // Staff login - skip OTP, go directly to Firebase
                FirebaseAuthManager.loginUser(
                    email    = email,
                    password = password,
                    deviceId = deviceId,
                    session  = session
                ) { result ->
                    when (result) {
                        is FirebaseAuthManager.LoginResult.Success -> {
                            // Retrieve Firebase ID token and custom claims
                            FirebaseAuthManager.getIdToken(forceRefresh = true,
                                onSuccess = { idToken ->
                                    session.saveFirebaseIdToken(idToken)
                                    
                                    // Get trusted role from custom claims
                                    FirebaseAuthManager.getTrustedRole(forceRefresh = false) { trustedRole ->
                                        session.saveTrustedRole(trustedRole)
                                        
                                        val resolvedRole = when (trustedRole) {
                                            "GUARD" -> RoleConfig.UserRole.GUARD
                                            "NURSE" -> RoleConfig.UserRole.NURSE
                                            "SUPER_ADMIN" -> RoleConfig.UserRole.SUPER_ADMIN
                                            else -> RoleConfig.UserRole.STUDENT
                                        }
                                        
                                        _uiState.update {
                                            it.copy(
                                                isLoading = false,
                                                userRole = resolvedRole,
                                                needsStationProfilePicker = (resolvedRole == RoleConfig.UserRole.GUARD || resolvedRole == RoleConfig.UserRole.NURSE),
                                                authSuccess = if (resolvedRole == RoleConfig.UserRole.SUPER_ADMIN) {
                                                    AuthSuccessData(
                                                        token = result.uid,
                                                        email = email,
                                                        userId = result.uid,
                                                        role = trustedRole.lowercase()
                                                    )
                                                } else null
                                            )
                                        }
                                    }
                                },
                                onError = { error ->
                                    _uiState.update { it.copy(isLoading = false, errorMessage = "Failed to get authentication token: $error") }
                                }
                            )
                        }
                        is FirebaseAuthManager.LoginResult.NeedsDeviceVerification -> {
                            // Should not happen for staff (they don't have device trust), but handle anyway
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    needsDeviceVerification = true,
                                    pendingUid = result.uid,
                                    pendingEmail = email,
                                    userRole = userRole
                                )
                            }
                        }
                        is FirebaseAuthManager.LoginResult.Failure ->
                            _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                    }
                }
                return@launch
            }
            
            // Student login - standard flow with OTP
            when (val result = repo.login(email, password)) {
                is AuthResult.Success -> {
                    FirebaseAuthManager.loginUser(
                        email    = email,
                        password = password,
                        deviceId = deviceId,
                        session  = session
                    ) { fbResult ->
                        when (fbResult) {
                            is FirebaseAuthManager.LoginResult.Success -> {
                                // Save Firebase ID token and trusted role
                                FirebaseAuthManager.getIdToken(forceRefresh = true,
                                    onSuccess = { idToken ->
                                        session.saveFirebaseIdToken(idToken)
                                        FirebaseAuthManager.getTrustedRole { trustedRole ->
                                            session.saveTrustedRole(trustedRole)
                                            _uiState.update { 
                                                it.copy(
                                                    isLoading = false,
                                                    authSuccess = result.data,
                                                    userRole = RoleConfig.UserRole.STUDENT
                                                ) 
                                            }
                                        }
                                    },
                                    onError = { 
                                        // Still allow login even if token retrieval fails
                                        _uiState.update { 
                                            it.copy(
                                                isLoading = false,
                                                authSuccess = result.data,
                                                userRole = RoleConfig.UserRole.STUDENT
                                            ) 
                                        }
                                    }
                                )
                            }
                            is FirebaseAuthManager.LoginResult.NeedsDeviceVerification ->
                                _uiState.update {
                                    it.copy(
                                        isLoading               = false,
                                        needsDeviceVerification = true,
                                        pendingUid              = fbResult.uid,
                                        pendingEmail            = email,
                                        userRole                = RoleConfig.UserRole.STUDENT
                                    )
                                }
                            else ->
                                _uiState.update { 
                                    it.copy(
                                        isLoading = false,
                                        authSuccess = result.data,
                                        userRole = RoleConfig.UserRole.STUDENT
                                    ) 
                                }
                        }
                    }
                }
                is AuthResult.Error -> loginFirebaseOnly(email, password)
            }
        }
    }

    private fun loginFirebaseOnly(email: String, password: String) {
        FirebaseAuthManager.loginUser(
            email    = email,
            password = password,
            deviceId = deviceId,
            session  = session
        ) { result ->
            when (result) {
                is FirebaseAuthManager.LoginResult.Success -> {
                    // Retrieve Firebase ID token and custom claims first
                    FirebaseAuthManager.getIdToken(forceRefresh = true,
                        onSuccess = { idToken ->
                            session.saveFirebaseIdToken(idToken)
                            
                            FirebaseAuthManager.getTrustedRole { trustedRole ->
                                session.saveTrustedRole(trustedRole)
                                
                                // Load profile from Firestore to get fullName
                                val uid = result.uid
                                com.google.firebase.firestore.FirebaseFirestore.getInstance()
                                    .collection("users").document(uid).get()
                                    .addOnSuccessListener { snap ->
                                        val firstName = snap.getString("first_name") ?: ""
                                        val lastName = snap.getString("last_name") ?: ""
                                        val fullName = "$firstName $lastName".trim().ifBlank { email.substringBefore('@') }
                                        
                                        session.saveSosProfile(
                                            ecName = snap.getString("emergencyContactName") ?: "",
                                            ecPhone = snap.getString("emergencyContactPhone") ?: "",
                                            bloodType = snap.getString("blood_type") ?: "",
                                            fullName = fullName,
                                            allergies = snap.getString("allergies") ?: "",
                                            conditions = snap.getString("medicalConditions") ?: ""
                                        )
                                        
                                        _uiState.update {
                                            it.copy(
                                                isLoading   = false,
                                                authSuccess = AuthSuccessData(
                                                    token = result.uid, email = email,
                                                    userId = result.uid, role = trustedRole.lowercase()
                                                )
                                            )
                                        }
                                    }
                                    .addOnFailureListener {
                                        _uiState.update {
                                            it.copy(
                                                isLoading   = false,
                                                authSuccess = AuthSuccessData(
                                                    token = result.uid, email = email,
                                                    userId = result.uid, role = trustedRole.lowercase()
                                                )
                                            )
                                        }
                                    }
                            }
                        },
                        onError = { error ->
                            _uiState.update { it.copy(isLoading = false, errorMessage = "Failed to get authentication token: $error") }
                        }
                    )
                }
                is FirebaseAuthManager.LoginResult.NeedsDeviceVerification ->
                    _uiState.update {
                        it.copy(
                            isLoading               = false,
                            needsDeviceVerification = true,
                            pendingUid              = result.uid,
                            pendingEmail            = email
                        )
                    }
                is FirebaseAuthManager.LoginResult.Failure ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
            }
        }
    }

    fun trustDeviceAndFinishLogin() {
        val uid   = _uiState.value.pendingUid
        val email = _uiState.value.pendingEmail
        if (uid.isBlank()) return
        FirebaseAuthManager.trustDevice(uid, deviceId) {
            _uiState.update {
                it.copy(
                    isLoading               = false,
                    needsDeviceVerification = false,
                    authSuccess             = AuthSuccessData(
                        token = uid, email = email, userId = uid, role = "user"
                    )
                )
            }
        }
    }

    // ── Forgot password (Firebase) ────────────────────────────────────────────

    /**
     * Sends a Firebase password-reset email to [email].
     * Sets [AuthUiState.resetSentTo] on success, [AuthUiState.resetError] on failure.
     */
    fun sendPasswordReset(email: String) {
        val trimmed = email.trim()
        if (trimmed.isBlank() || !trimmed.contains('@')) {
            _uiState.update { it.copy(resetError = "Please enter a valid email address.") }
            return
        }

        _uiState.update { it.copy(resetLoading = true, resetError = null, resetSentTo = null) }
        viewModelScope.launch {
            try {
                FirebaseAuth.getInstance().sendPasswordResetEmail(trimmed).await()
                _uiState.update {
                    it.copy(resetLoading = false, resetSentTo = trimmed)
                }
            } catch (e: com.google.firebase.auth.FirebaseAuthInvalidCredentialsException) {
                _uiState.update {
                    it.copy(resetLoading = false,
                        resetError = "The email address is not valid.")
                }
            } catch (e: com.google.firebase.FirebaseTooManyRequestsException) {
                _uiState.update {
                    it.copy(resetLoading = false,
                        resetError = "Too many requests. Please wait a moment and try again.")
                }
            } catch (e: java.net.UnknownHostException) {
                _uiState.update {
                    it.copy(resetLoading = false,
                        resetError = "Network error — check your connection.")
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(resetLoading = false,
                        resetError = e.message?.takeIf { m -> m.isNotBlank() }
                            ?: "Could not send reset email. Please try again.")
                }
            }
        }
    }

    fun clearResetState() = _uiState.update {
        it.copy(resetLoading = false, resetSentTo = null, resetError = null)
    }

    // ── Registration — EmailJS OTP ────────────────────────────────────────────

    /** Step 1 (sign-up): send OTP via sign-up template. */
    fun sendOtp(email: String) {
        _uiState.update { it.copy(isLoading = true, errorMessage = null, otpSent = false) }
        viewModelScope.launch {
            when (val result = EmailJsOtpService.sendSignUpOtp(toEmail = email)) {
                is EmailJsOtpService.OtpSendResult.Success ->
                    _uiState.update { it.copy(isLoading = false, otpSent = true, pendingEmail = email) }
                is EmailJsOtpService.OtpSendResult.Failure ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
            }
        }
    }

    /** Step 1 (new-device login): send OTP via new-device security template. */
    fun sendNewDeviceOtp(email: String) {
        _uiState.update { it.copy(isLoading = true, errorMessage = null, otpSent = false) }
        viewModelScope.launch {
            when (val result = EmailJsOtpService.sendNewDeviceOtp(toEmail = email)) {
                is EmailJsOtpService.OtpSendResult.Success ->
                    _uiState.update { it.copy(isLoading = false, otpSent = true, pendingEmail = email) }
                is EmailJsOtpService.OtpSendResult.Failure ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
            }
        }
    }

    /** Step 2: verify the entered code in-app. */
    fun verifyOtp(email: String, code: String) {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        when (EmailJsOtpService.verify(email, code)) {
            EmailJsOtpService.OtpVerifyResult.Success ->
                _uiState.update { it.copy(isLoading = false, otpVerified = true) }
            EmailJsOtpService.OtpVerifyResult.InvalidOrExpired ->
                _uiState.update {
                    it.copy(isLoading = false,
                        errorMessage = "The code is incorrect or has expired. Please request a new one.")
                }
        }
    }

    /** Step 3: create Firebase Auth account + Firestore record. */
    fun completeRegistration(email: String, password: String, studentNumber: String) {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            // Build full name from SignUpDraft
            val fullName = buildString {
                append(com.example.loginapp.data.SignUpDraft.firstName.trim())
                val mid = com.example.loginapp.data.SignUpDraft.middleName.trim()
                if (!com.example.loginapp.data.SignUpDraft.middleNameNA && mid.isNotBlank()) append(" $mid")
                append(" ${com.example.loginapp.data.SignUpDraft.lastName.trim()}")
            }.ifBlank { email.substringBefore('@') }
            
            // Get primary emergency contact (prefer mother, then father, then first extra contact)
            val emergencyContact = when {
                com.example.loginapp.data.SignUpDraft.mother.name.isNotBlank() ->
                    com.example.loginapp.data.SignUpDraft.mother
                com.example.loginapp.data.SignUpDraft.father.name.isNotBlank() ->
                    com.example.loginapp.data.SignUpDraft.father
                com.example.loginapp.data.SignUpDraft.extraContacts.isNotEmpty() ->
                    com.example.loginapp.data.SignUpDraft.extraContacts.first()
                else -> com.example.loginapp.data.EmergencyContact()
            }
            
            val ktorResult = repo.register(email, password, studentNumber)
            FirebaseAuthManager.completeVerifiedSignUp(
                email                 = email,
                password              = password,
                studentId             = studentNumber,
                schoolId              = "STI College Global City",
                campus                = "STI College Global City",
                firstName             = fullName.split(" ").firstOrNull() ?: "",
                lastName              = fullName.split(" ").lastOrNull() ?: "",
                fullName              = fullName,
                bloodType             = com.example.loginapp.data.SignUpDraft.bloodType,
                allergies             = com.example.loginapp.data.SignUpDraft.allergies,
                conditions            = com.example.loginapp.data.SignUpDraft.conditions.joinToString(", "),
                emergencyContactName  = emergencyContact.name,
                emergencyContactPhone = emergencyContact.number,
                deviceId  = deviceId,
                session   = session,
                onSuccess = { uid ->
                    // Save full name to session so greeting card can use it
                    session.saveSosProfile(
                        ecName    = session.getEcName(),
                        ecPhone   = session.getEcPhone(),
                        bloodType = com.example.loginapp.data.SignUpDraft.bloodType,
                        fullName  = fullName
                    )
                    
                    val successData = when (ktorResult) {
                        is AuthResult.Success -> ktorResult.data
                        else -> AuthSuccessData(
                            token = uid, email = email,
                            userId = uid, role = "user",
                            studentNumber = studentNumber
                        )
                    }
                    _uiState.update {
                        it.copy(isLoading = false, authSuccess = successData, otpVerified = false)
                    }
                },
                onError = { msg ->
                    when (ktorResult) {
                        is AuthResult.Success ->
                            _uiState.update {
                                it.copy(isLoading = false, authSuccess = ktorResult.data, otpVerified = false)
                            }
                        else ->
                            _uiState.update { it.copy(isLoading = false, errorMessage = msg) }
                    }
                }
            )
        }
    }

    // ── State reset helpers ───────────────────────────────────────────────────

    fun clearAuthSuccess()        = _uiState.update { it.copy(authSuccess = null) }
    fun clearOtpSent()            = _uiState.update { it.copy(otpSent = false) }
    fun clearError()              = _uiState.update { it.copy(errorMessage = null) }
    fun clearDeviceVerification() = _uiState.update {
        it.copy(needsDeviceVerification = false, pendingUid = "", pendingEmail = "")
    }
}



