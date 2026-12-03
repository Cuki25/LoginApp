package com.example.loginapp.ui.auth

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.loginapp.FirebaseAuthManager
import com.example.loginapp.data.AuthRepository
import com.example.loginapp.data.AuthResult
import com.example.loginapp.data.AuthSuccessData
import com.example.loginapp.data.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// ── UI State ──────────────────────────────────────────────────────────────────

data class AuthUiState(
    val isLoading:    Boolean = false,
    val errorMessage: String? = null,
    val authSuccess:  AuthSuccessData? = null,
    val otpSent:      Boolean = false,
    val otpVerified:  Boolean = false,
    val pendingEmail: String  = ""
)

/**
 * Shared ViewModel for LoginScreen, RegisterScreen, and OtpVerificationScreen.
 *
 * Authentication is dual-path:
 *  1. Ktor backend (`/auth/login`, `/auth/register`) — primary source of truth
 *     for roles, student_number, and the JWT token used for API calls.
 *  2. Firebase Auth + Firestore — mirrors the account so the app works with
 *     Firebase features (push notifications, offline data, etc.).
 *
 * On success both paths are attempted; a Firebase failure is logged but does
 * NOT block the user — the Ktor session is sufficient for the app to function.
 */
class AuthViewModel(app: Application) : AndroidViewModel(app) {

    private val repo    = AuthRepository()
    private val session = SessionManager(app)

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    // ── Login ─────────────────────────────────────────────────────────────────

    fun login(email: String, password: String) {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            when (val result = repo.login(email, password)) {
                is AuthResult.Success -> {
                    // 1. Ktor session saved inside AuthRepository/AppNavigation.
                    // 2. Mirror to Firebase in the background — non-blocking.
                    FirebaseAuthManager.loginUser(
                        email    = email,
                        password = password,
                        session  = session,
                        onSuccess = { /* Firebase session saved inside FirebaseAuthManager */ },
                        onError   = { /* Log but don't surface — Ktor session is sufficient */ }
                    )
                    _uiState.update { it.copy(isLoading = false, authSuccess = result.data) }
                }
                is AuthResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    // ── Registration ──────────────────────────────────────────────────────────

    fun sendOtp(email: String) {
        _uiState.update { it.copy(isLoading = true, errorMessage = null, otpSent = false) }
        viewModelScope.launch {
            when (val result = repo.sendOtp(email)) {
                is AuthResult.Success -> _uiState.update {
                    it.copy(isLoading = false, otpSent = true, pendingEmail = email)
                }
                is AuthResult.Error   -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    fun verifyOtp(email: String, code: String) {
        _uiState.update { it.copy(isLoading = true, errorMessage = null, otpVerified = false) }
        viewModelScope.launch {
            when (val result = repo.verifyOtp(email, code)) {
                is AuthResult.Success -> _uiState.update {
                    it.copy(isLoading = false, otpVerified = true)
                }
                is AuthResult.Error   -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    /**
     * Step 3: creates the Ktor account then mirrors it into Firebase.
     *
     * Called by [OtpVerificationScreen] right after the OTP is verified.
     * On Ktor success, [completeVerifiedSignUp] is called in the background so
     * the Firebase account is created without blocking the user.
     */
    fun completeRegistration(email: String, password: String, studentNumber: String) {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            when (val result = repo.register(email, password, studentNumber)) {
                is AuthResult.Success -> {
                    // Mirror to Firebase — non-blocking, failure tolerated.
                    FirebaseAuthManager.completeVerifiedSignUp(
                        email     = email,
                        password  = password,
                        studentId = studentNumber,
                        schoolId  = "STI College Global City",
                        campus    = "STI College Global City",
                        session   = session,
                        onSuccess = { /* Firebase UID stored inside FirebaseAuthManager */ },
                        onError   = { /* Log-only — Ktor account already created */ }
                    )
                    _uiState.update {
                        it.copy(isLoading = false, authSuccess = result.data, otpVerified = false)
                    }
                }
                is AuthResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    // ── State reset helpers ───────────────────────────────────────────────────

    fun clearAuthSuccess() = _uiState.update { it.copy(authSuccess = null) }
    fun clearOtpSent()     = _uiState.update { it.copy(otpSent = false) }
    fun clearError()       = _uiState.update { it.copy(errorMessage = null) }
}
