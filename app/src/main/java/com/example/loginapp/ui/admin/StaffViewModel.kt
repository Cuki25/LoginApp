package com.example.loginapp.ui.admin

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.loginapp.data.SessionManager
import com.example.loginapp.data.repository.PINResetRequestSummary
import com.example.loginapp.data.repository.StaffAuthResult
import com.example.loginapp.data.repository.StaffProfileSummary
import com.example.loginapp.data.repository.StaffRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel for Staff Authentication and Profile Management
 * 
 * Coordinates with StaffRepository for server-side PIN authentication
 * and profile operations.
 */
class StaffViewModel(application: Application) : AndroidViewModel(application) {
    
    private val sessionManager = SessionManager(application)
    private val repository = StaffRepository(
        baseUrl = "https://medkit-backend.onrender.com",
        sessionManager = sessionManager
    )
    
    private val _uiState = MutableStateFlow(StaffUiState())
    val uiState: StateFlow<StaffUiState> = _uiState.asStateFlow()
    
    // ═══════════════════════════════════════════════════════════════════════════
    // PROFILE LOADING
    // ═══════════════════════════════════════════════════════════════════════════
    
    fun loadProfiles() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            repository.getStationProfiles().fold(
                onSuccess = { profiles ->
                    _uiState.update { 
                        it.copy(
                            profiles = profiles,
                            isLoading = false,
                            error = null
                        )
                    }
                },
                onFailure = { exception ->
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            error = "Failed to load profiles: ${exception.message}"
                        )
                    }
                }
            )
        }
    }
    
    // ═══════════════════════════════════════════════════════════════════════════
    // PIN AUTHENTICATION
    // ═══════════════════════════════════════════════════════════════════════════
    
    fun authenticateWithPIN(
        profileId: String,
        pin: String,
        deviceId: String,
        onSuccess: (sessionToken: String, name: String, employeeId: String, stationType: String) -> Unit,
        onError: (message: String) -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthenticating = true) }
            
            when (val result = repository.authenticateWithPIN(profileId, pin, deviceId)) {
                is StaffAuthResult.Success -> {
                    _uiState.update { it.copy(isAuthenticating = false) }
                    onSuccess(
                        result.sessionToken,
                        result.name,
                        result.employeeId,
                        result.stationType
                    )
                }
                is StaffAuthResult.Error -> {
                    _uiState.update { it.copy(isAuthenticating = false) }
                    onError(result.message)
                }
            }
        }
    }
    
    // ═══════════════════════════════════════════════════════════════════════════
    // SESSION VALIDATION
    // ═══════════════════════════════════════════════════════════════════════════
    
    fun validateSession(
        profileId: String,
        sessionToken: String,
        deviceId: String,
        onInvalid: () -> Unit
    ) {
        viewModelScope.launch {
            val isValid = repository.validateSession(profileId, sessionToken, deviceId)
            if (!isValid) {
                onInvalid()
            }
        }
    }
    
    // ═══════════════════════════════════════════════════════════════════════════
    // SESSION RELEASE
    // ═══════════════════════════════════════════════════════════════════════════
    
    fun releaseSession(
        profileId: String,
        sessionToken: String,
        onComplete: () -> Unit
    ) {
        viewModelScope.launch {
            repository.releaseSession(profileId, sessionToken)
            onComplete()
        }
    }
    
    // ═══════════════════════════════════════════════════════════════════════════
    // PIN RECOVERY
    // ═══════════════════════════════════════════════════════════════════════════
    
    fun requestPINReset(
        profileId: String,
        reason: String,
        onSuccess: (message: String) -> Unit,
        onError: (message: String) -> Unit
    ) {
        viewModelScope.launch {
            repository.requestPINReset(profileId, reason).fold(
                onSuccess = { message -> onSuccess(message) },
                onFailure = { exception -> onError("Failed: ${exception.message}") }
            )
        }
    }
    
    fun loadPINResetRequests() {
        viewModelScope.launch {
            repository.getPINResetRequests().fold(
                onSuccess = { requests ->
                    _uiState.update { it.copy(pinResetRequests = requests) }
                },
                onFailure = { exception ->
                    _uiState.update { 
                        it.copy(error = "Failed to load PIN reset requests: ${exception.message}")
                    }
                }
            )
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
// UI STATE
// ═══════════════════════════════════════════════════════════════════════════════

data class StaffUiState(
    val profiles: List<StaffProfileSummary> = emptyList(),
    val pinResetRequests: List<PINResetRequestSummary> = emptyList(),
    val isLoading: Boolean = false,
    val isAuthenticating: Boolean = false,
    val error: String? = null
)
