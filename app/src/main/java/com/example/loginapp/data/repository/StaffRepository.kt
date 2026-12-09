package com.example.loginapp.data.repository

import android.util.Log
import com.example.loginapp.FirebaseAuthManager
import com.example.loginapp.data.SessionManager
import com.example.loginapp.data.models.StaffProfile
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.tasks.await
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Staff Repository - Server-side PIN authentication and profile management
 * 
 * SECURITY ARCHITECTURE:
 * - All operations use Firebase ID token authentication
 * - PIN verification happens server-side (never client-side)
 * - Session tokens are issued by trusted backend
 * - Progressive lockout enforced server-side
 * 
 * AUTHENTICATION FLOW:
 * 1. Station account logs in with Firebase
 * 2. User selects staff profile
 * 3. User enters PIN
 * 4. Repository sends authenticated request with Firebase ID token + PIN
 * 5. Backend verifies PIN, issues session token
 * 6. Session token used for subsequent staff operations
 */
class StaffRepository(
    private val baseUrl: String,
    private val sessionManager: SessionManager
) {
    
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .build()
    
    companion object {
        private const val TAG = "StaffRepository"
        private const val JSON_MEDIA_TYPE = "application/json; charset=utf-8"
    }
    
    // ═══════════════════════════════════════════════════════════════════════════
    // STAFF AUTHENTICATION
    // ═══════════════════════════════════════════════════════════════════════════
    
    /**
     * Authenticate staff member with PIN
     * 
     * POST /staff/authenticate
     * 
     * SECURITY:
     * - Requires authenticated station account (Firebase ID token)
     * - PIN verified server-side only
     * - Progressive lockout enforced server-side
     * - Returns session token on success
     * 
     * @param profileId Staff profile ID
     * @param pin 4-digit PIN
     * @param deviceId Unique device identifier
     * @return StaffAuthResult with session token or error
     */
    suspend fun authenticateWithPIN(
        profileId: String,
        pin: String,
        deviceId: String
    ): StaffAuthResult = suspendCancellableCoroutine { continuation ->
        
        // Get Firebase ID token
        FirebaseAuthManager.getIdToken(
            forceRefresh = false,
            onSuccess = { idToken ->
                try {
                    val requestBody = JSONObject().apply {
                        put("profileId", profileId)
                        put("pin", pin)
                        put("deviceId", deviceId)
                    }.toString().toRequestBody(JSON_MEDIA_TYPE.toMediaType())
                    
                    val request = Request.Builder()
                        .url("$baseUrl/staff/authenticate")
                        .addHeader("Authorization", "Bearer $idToken")
                        .addHeader("Content-Type", "application/json")
                        .post(requestBody)
                        .build()
                    
                    client.newCall(request).execute().use { response ->
                        val body = response.body?.string() ?: ""
                        val json = JSONObject(body)
                        
                        if (response.isSuccessful) {
                            val sessionToken = json.getString("sessionToken")
                            val employeeId = json.getString("employeeId")
                            val name = json.getString("name")
                            val stationType = json.getString("stationType")
                            val expiresAt = json.getLong("expiresAt")
                            
                            // Save staff session locally
                            sessionManager.saveActiveStaffProfile(
                                profileId = profileId,
                                name = name,
                                sessionToken = sessionToken,
                                employeeId = employeeId,
                                stationType = stationType
                            )
                            
                            if (continuation.isActive) {
                                continuation.resume(StaffAuthResult.Success(
                                    sessionToken = sessionToken,
                                    profileId = profileId,
                                    employeeId = employeeId,
                                    name = name,
                                    stationType = stationType,
                                    expiresAt = expiresAt
                                ))
                            }
                        } else {
                            val error = json.optString("error", "Authentication failed")
                            Log.e(TAG, "PIN authentication failed: $error")
                            
                            if (continuation.isActive) {
                                continuation.resume(StaffAuthResult.Error(error))
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "PIN authentication error", e)
                    if (continuation.isActive) {
                        continuation.resume(StaffAuthResult.Error("Authentication failed: ${e.message}"))
                    }
                }
            },
            onError = { error ->
                Log.e(TAG, "Failed to get Firebase ID token: $error")
                if (continuation.isActive) {
                    continuation.resume(StaffAuthResult.Error("Not authenticated. Please log in first."))
                }
            }
        )
    }
    
    /**
     * Validate active staff session
     * 
     * POST /staff/validate-session
     * 
     * @return true if session is still valid, false otherwise
     */
    suspend fun validateSession(
        profileId: String,
        sessionToken: String,
        deviceId: String
    ): Boolean = suspendCancellableCoroutine { continuation ->
        
        FirebaseAuthManager.getIdToken(
            forceRefresh = false,
            onSuccess = { idToken ->
                try {
                    val requestBody = JSONObject().apply {
                        put("profileId", profileId)
                        put("sessionToken", sessionToken)
                        put("deviceId", deviceId)
                    }.toString().toRequestBody(JSON_MEDIA_TYPE.toMediaType())
                    
                    val request = Request.Builder()
                        .url("$baseUrl/staff/validate-session")
                        .addHeader("Authorization", "Bearer $idToken")
                        .addHeader("Content-Type", "application/json")
                        .post(requestBody)
                        .build()
                    
                    client.newCall(request).execute().use { response ->
                        val valid = response.isSuccessful
                        
                        if (!valid) {
                            // Session invalid - clear local session
                            sessionManager.clearActiveStaffProfile()
                        }
                        
                        if (continuation.isActive) {
                            continuation.resume(valid)
                        }
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Session validation error", e)
                    if (continuation.isActive) {
                        continuation.resume(false)
                    }
                }
            },
            onError = { error ->
                Log.e(TAG, "Failed to get Firebase ID token: $error")
                if (continuation.isActive) {
                    continuation.resume(false)
                }
            }
        )
    }
    
    /**
     * Release staff session (logout)
     * 
     * POST /staff/release-session
     */
    suspend fun releaseSession(
        profileId: String,
        sessionToken: String
    ): Result<Unit> = suspendCancellableCoroutine { continuation ->
        
        FirebaseAuthManager.getIdToken(
            forceRefresh = false,
            onSuccess = { idToken ->
                try {
                    val requestBody = JSONObject().apply {
                        put("profileId", profileId)
                        put("sessionToken", sessionToken)
                    }.toString().toRequestBody(JSON_MEDIA_TYPE.toMediaType())
                    
                    val request = Request.Builder()
                        .url("$baseUrl/staff/release-session")
                        .addHeader("Authorization", "Bearer $idToken")
                        .addHeader("Content-Type", "application/json")
                        .post(requestBody)
                        .build()
                    
                    client.newCall(request).execute().use { response ->
                        // Clear local session regardless of server response
                        sessionManager.clearActiveStaffProfile()
                        
                        if (continuation.isActive) {
                            if (response.isSuccessful) {
                                continuation.resume(Result.success(Unit))
                            } else {
                                continuation.resume(Result.failure(Exception("Failed to release session")))
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Session release error", e)
                    // Still clear local session
                    sessionManager.clearActiveStaffProfile()
                    
                    if (continuation.isActive) {
                        continuation.resume(Result.failure(e))
                    }
                }
            },
            onError = { error ->
                Log.e(TAG, "Failed to get Firebase ID token: $error")
                // Still clear local session
                sessionManager.clearActiveStaffProfile()
                
                if (continuation.isActive) {
                    continuation.resume(Result.failure(Exception(error)))
                }
            }
        )
    }
    
    // ═══════════════════════════════════════════════════════════════════════════
    // STAFF PROFILE MANAGEMENT
    // ═══════════════════════════════════════════════════════════════════════════
    
    /**
     * Get staff profiles for authenticated station
     * 
     * GET /staff/profiles
     * 
     * Returns all staff profiles belonging to the current station account.
     */
    suspend fun getStationProfiles(): Result<List<StaffProfileSummary>> = 
        suspendCancellableCoroutine { continuation ->
        
        FirebaseAuthManager.getIdToken(
            forceRefresh = false,
            onSuccess = { idToken ->
                try {
                    val request = Request.Builder()
                        .url("$baseUrl/staff/profiles")
                        .addHeader("Authorization", "Bearer $idToken")
                        .get()
                        .build()
                    
                    client.newCall(request).execute().use { response ->
                        val body = response.body?.string() ?: ""
                        
                        if (response.isSuccessful) {
                            val json = JSONObject(body)
                            val profilesArray = json.getJSONArray("profiles")
                            val profiles = mutableListOf<StaffProfileSummary>()
                            
                            for (i in 0 until profilesArray.length()) {
                                val profileJson = profilesArray.getJSONObject(i)
                                profiles.add(StaffProfileSummary(
                                    profileId = profileJson.getString("profileId"),
                                    employeeId = profileJson.getString("employeeId"),
                                    name = profileJson.getString("name"),
                                    stationType = profileJson.getString("stationType"),
                                    accountStatus = profileJson.getString("accountStatus"),
                                    hasPIN = profileJson.getBoolean("hasPIN"),
                                    isActiveSession = profileJson.getBoolean("isActiveSession")
                                ))
                            }
                            
                            if (continuation.isActive) {
                                continuation.resume(Result.success(profiles))
                            }
                        } else {
                            val errorJson = JSONObject(body)
                            val error = errorJson.optString("error", "Failed to fetch profiles")
                            Log.e(TAG, "Get profiles failed: $error")
                            
                            if (continuation.isActive) {
                                continuation.resume(Result.failure(Exception(error)))
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Get profiles error", e)
                    if (continuation.isActive) {
                        continuation.resume(Result.failure(e))
                    }
                }
            },
            onError = { error ->
                Log.e(TAG, "Failed to get Firebase ID token: $error")
                if (continuation.isActive) {
                    continuation.resume(Result.failure(Exception(error)))
                }
            }
        )
    }
    
    // ═══════════════════════════════════════════════════════════════════════════
    // PIN RECOVERY
    // ═══════════════════════════════════════════════════════════════════════════
    
    /**
     * Request PIN reset
     * 
     * POST /staff/request-pin-reset
     * 
     * Creates a pending recovery request for Super Admin approval.
     */
    suspend fun requestPINReset(
        profileId: String,
        reason: String
    ): Result<String> = suspendCancellableCoroutine { continuation ->
        
        FirebaseAuthManager.getIdToken(
            forceRefresh = false,
            onSuccess = { idToken ->
                try {
                    val requestBody = JSONObject().apply {
                        put("profileId", profileId)
                        put("reason", reason)
                    }.toString().toRequestBody(JSON_MEDIA_TYPE.toMediaType())
                    
                    val request = Request.Builder()
                        .url("$baseUrl/staff/request-pin-reset")
                        .addHeader("Authorization", "Bearer $idToken")
                        .addHeader("Content-Type", "application/json")
                        .post(requestBody)
                        .build()
                    
                    client.newCall(request).execute().use { response ->
                        val body = response.body?.string() ?: ""
                        val json = JSONObject(body)
                        
                        if (response.isSuccessful) {
                            val requestId = json.getString("requestId")
                            val message = json.getString("message")
                            
                            if (continuation.isActive) {
                                continuation.resume(Result.success(message))
                            }
                        } else {
                            val error = json.optString("error", "Failed to request PIN reset")
                            Log.e(TAG, "PIN reset request failed: $error")
                            
                            if (continuation.isActive) {
                                continuation.resume(Result.failure(Exception(error)))
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "PIN reset request error", e)
                    if (continuation.isActive) {
                        continuation.resume(Result.failure(e))
                    }
                }
            },
            onError = { error ->
                Log.e(TAG, "Failed to get Firebase ID token: $error")
                if (continuation.isActive) {
                    continuation.resume(Result.failure(Exception(error)))
                }
            }
        )
    }
    
    /**
     * Get PIN reset requests for station
     * 
     * GET /staff/pin-reset-requests
     */
    suspend fun getPINResetRequests(): Result<List<PINResetRequestSummary>> = 
        suspendCancellableCoroutine { continuation ->
        
        FirebaseAuthManager.getIdToken(
            forceRefresh = false,
            onSuccess = { idToken ->
                try {
                    val request = Request.Builder()
                        .url("$baseUrl/staff/pin-reset-requests")
                        .addHeader("Authorization", "Bearer $idToken")
                        .get()
                        .build()
                    
                    client.newCall(request).execute().use { response ->
                        val body = response.body?.string() ?: ""
                        
                        if (response.isSuccessful) {
                            val json = JSONObject(body)
                            val requestsArray = json.getJSONArray("requests")
                            val requests = mutableListOf<PINResetRequestSummary>()
                            
                            for (i in 0 until requestsArray.length()) {
                                val requestJson = requestsArray.getJSONObject(i)
                                requests.add(PINResetRequestSummary(
                                    requestId = requestJson.getString("requestId"),
                                    profileId = requestJson.getString("profileId"),
                                    staffName = requestJson.getString("staffName"),
                                    reason = requestJson.getString("reason"),
                                    status = requestJson.getString("status")
                                ))
                            }
                            
                            if (continuation.isActive) {
                                continuation.resume(Result.success(requests))
                            }
                        } else {
                            val errorJson = JSONObject(body)
                            val error = errorJson.optString("error", "Failed to fetch requests")
                            Log.e(TAG, "Get PIN reset requests failed: $error")
                            
                            if (continuation.isActive) {
                                continuation.resume(Result.failure(Exception(error)))
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Get PIN reset requests error", e)
                    if (continuation.isActive) {
                        continuation.resume(Result.failure(e))
                    }
                }
            },
            onError = { error ->
                Log.e(TAG, "Failed to get Firebase ID token: $error")
                if (continuation.isActive) {
                    continuation.resume(Result.failure(Exception(error)))
                }
            }
        )
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
// RESULT TYPES
// ═══════════════════════════════════════════════════════════════════════════════

sealed class StaffAuthResult {
    data class Success(
        val sessionToken: String,
        val profileId: String,
        val employeeId: String,
        val name: String,
        val stationType: String,
        val expiresAt: Long
    ) : StaffAuthResult()
    
    data class Error(val message: String) : StaffAuthResult()
}

data class StaffProfileSummary(
    val profileId: String,
    val employeeId: String,
    val name: String,
    val stationType: String,
    val accountStatus: String,
    val hasPIN: Boolean,
    val isActiveSession: Boolean
)

data class PINResetRequestSummary(
    val requestId: String,
    val profileId: String,
    val staffName: String,
    val reason: String,
    val status: String
)
