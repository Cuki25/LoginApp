package com.medkit.routing

import com.google.cloud.firestore.FieldValue
import com.medkit.auth.*
import com.medkit.firebase.FirebaseAdmin
import com.medkit.services.AuditService
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable
import org.mindrot.jbcrypt.BCrypt
import java.util.UUID
import kotlin.math.min
import kotlin.math.pow

/**
 * Staff Authentication Routes
 * 
 * Handles server-side PIN verification, session management, and recovery
 * for Guard and Nurse personnel.
 * 
 * SECURITY ARCHITECTURE:
 * - PIN credentials stored server-side with BCrypt hashing
 * - Rate limiting and progressive lockout
 * - Session token-based authentication
 * - Device-bound sessions
 * - Server-side PIN recovery workflow
 */
fun Route.staffAuthRoutes() {
    
    authenticate("firebase-auth") {
        route("/staff") {
            
            /**
             * Verify staff PIN and establish session
             * 
             * POST /staff/authenticate
             * Body: {
             *   "profileId": "staff_profile_xyz",
             *   "pin": "1234",
             *   "deviceId": "unique_device_identifier"
             * }
             * 
             * SECURITY:
             * - Requires authenticated station account (Guard/Nurse role)
             * - Server-side PIN verification with BCrypt
             * - Progressive lockout enforcement
             * - Single active session per profile
             * - Device binding
             * 
             * Returns session token on success
             */
            post("/authenticate") {
                val user = call.requireStaff() ?: return@post
                
                try {
                    val request = call.receive<StaffAuthRequest>()
                    
                    if (request.pin.length != 4 || !request.pin.all { it.isDigit() }) {
                        return@post call.respond(
                            HttpStatusCode.BadRequest,
                            mapOf("error" to "PIN must be exactly 4 digits")
                        )
                    }
                    
                    val firestore = FirebaseAdmin.getFirestore()
                    val profileRef = firestore.collection("staff_profiles").document(request.profileId)
                    
                    // Track audit events to log after transaction
                    var auditEvent: suspend () -> Unit = {}
                    
                    // Use transaction to prevent race conditions
                    val result = firestore.runTransaction { transaction ->
                        val snapshot = transaction.get(profileRef).get()
                        
                        if (!snapshot.exists()) {
                            return@runTransaction AuthResult.error("Staff profile not found")
                        }
                        
                        val profileData = snapshot.data ?: return@runTransaction AuthResult.error("Invalid profile data")
                        
                        // Verify this profile belongs to the authenticated station account
                        val stationUid = profileData["stationUid"] as? String
                        if (stationUid != user.uid) {
                            auditEvent = {
                                AuditService.logFailedAuth(
                                    uid = user.uid,
                                    attemptType = "STAFF_PIN_WRONG_STATION",
                                    reason = "Profile ${request.profileId} does not belong to station ${user.uid}"
                                )
                            }
                            return@runTransaction AuthResult.error("Unauthorized: Profile does not belong to your station")
                        }
                        
                        // Check account status
                        val accountStatus = profileData["accountStatus"] as? String ?: "PENDING"
                        if (accountStatus == "SUSPENDED") {
                            return@runTransaction AuthResult.error("Account is suspended. Contact administrator.")
                        }
                        if (accountStatus != "ACTIVE") {
                            return@runTransaction AuthResult.error("Account is not active. Status: $accountStatus")
                        }
                        
                        // Check lockout status
                        val lockoutUntil = profileData["lockoutUntil"] as? com.google.cloud.Timestamp
                        if (lockoutUntil != null) {
                            val lockoutMillis = lockoutUntil.toDate().time
                            val nowMillis = System.currentTimeMillis()
                            
                            if (nowMillis < lockoutMillis) {
                                val remainingSeconds = ((lockoutMillis - nowMillis) / 1000).toInt()
                                val remainingMinutes = (remainingSeconds / 60)
                                
                                return@runTransaction AuthResult.error(
                                    if (remainingMinutes > 0) {
                                        "Account locked. Try again in $remainingMinutes minute(s)."
                                    } else {
                                        "Account locked. Try again in $remainingSeconds second(s)."
                                    }
                                )
                            }
                        }
                        
                        // Verify PIN
                        val pinHash = profileData["pinHash"] as? String
                        if (pinHash.isNullOrEmpty()) {
                            return@runTransaction AuthResult.error("PIN not set for this profile")
                        }
                        
                        val pinValid = BCrypt.checkpw(request.pin, pinHash)
                        
                        if (!pinValid) {
                            // Increment failed attempts
                            val failedAttempts = ((profileData["failedAttempts"] as? Long) ?: 0).toInt() + 1
                            val lockoutCycleCount = ((profileData["lockoutCycleCount"] as? Long) ?: 0).toInt()
                            
                            // Calculate lockout duration (progressive)
                            // First 5 attempts: 30 seconds
                            // Next 5 attempts: 30 minutes
                            // Further attempts: exponentially longer
                            val lockoutDuration = when {
                                failedAttempts <= 5 -> 30 * 1000L  // 30 seconds
                                failedAttempts <= 10 -> 30 * 60 * 1000L  // 30 minutes
                                else -> {
                                    // Exponential: 1 hour * 2^(cycle-2), max 24 hours
                                    val cycle = (failedAttempts - 10) / 5
                                    val hours = min(2.0.pow(cycle).toLong(), 24L)
                                    hours * 60 * 60 * 1000L
                                }
                            }
                            
                            val newLockoutUntil = com.google.cloud.Timestamp.of(
                                java.sql.Timestamp(System.currentTimeMillis() + lockoutDuration)
                            )
                            
                            // Update failed attempt tracking
                            transaction.update(profileRef, mapOf(
                                "failedAttempts" to failedAttempts,
                                "lockoutUntil" to newLockoutUntil,
                                "lockoutCycleCount" to if (failedAttempts % 5 == 0) lockoutCycleCount + 1 else lockoutCycleCount,
                                "lastActivity" to FieldValue.serverTimestamp()
                            ))
                            
                            // Schedule audit log after transaction
                            auditEvent = {
                                AuditService.logFailedAuth(
                                    uid = user.uid,
                                    attemptType = "STAFF_PIN_INCORRECT",
                                    reason = "Profile ${request.profileId}, attempt $failedAttempts"
                                )
                            }
                            
                            return@runTransaction AuthResult.error(
                                "Incorrect PIN. Account locked for ${lockoutDuration / 1000} seconds. " +
                                "Attempt $failedAttempts."
                            )
                        }
                        
                        // ═══════════════════════════════════════════════════════════
                        // PIN VALID - Establish session
                        // ═══════════════════════════════════════════════════════════
                        
                        // Check if another session is active
                        val activeSessionToken = profileData["activeSessionToken"] as? String
                        val activeDeviceId = profileData["activeDeviceId"] as? String
                        
                        if (activeSessionToken != null && activeDeviceId != request.deviceId) {
                            // Another device has an active session
                            // For now, force release (could make this configurable)
                            println("[StaffAuth] Force-releasing session for profile ${request.profileId} from device $activeDeviceId")
                        }
                        
                        // Generate new session token
                        val sessionToken = UUID.randomUUID().toString()
                        val sessionExpiry = System.currentTimeMillis() + (8 * 60 * 60 * 1000)  // 8 hours
                        
                        // Update profile with session info
                        transaction.update(profileRef, mapOf(
                            "activeSessionToken" to sessionToken,
                            "activeDeviceId" to request.deviceId,
                            "sessionStartedAt" to FieldValue.serverTimestamp(),
                            "sessionExpiresAt" to com.google.cloud.Timestamp.of(java.sql.Timestamp(sessionExpiry)),
                            "failedAttempts" to 0,  // Reset on successful auth
                            "lockoutUntil" to null,
                            "lockoutCycleCount" to 0,
                            "lastActivity" to FieldValue.serverTimestamp()
                        ))
                        
                        // Create session document
                        val sessionRef = profileRef.collection("sessions").document(sessionToken)
                        transaction.set(sessionRef, mapOf(
                            "sessionToken" to sessionToken,
                            "deviceId" to request.deviceId,
                            "stationUid" to user.uid,
                            "profileId" to request.profileId,
                            "startedAt" to FieldValue.serverTimestamp(),
                            "expiresAt" to com.google.cloud.Timestamp.of(java.sql.Timestamp(sessionExpiry)),
                            "status" to "ACTIVE",
                            "lastActivity" to FieldValue.serverTimestamp()
                        ))
                        
                        // Schedule audit log after transaction
                        val employeeId = profileData["employeeId"] as? String ?: ""
                        val stationType = profileData["stationType"] as? String ?: "UNKNOWN"
                        auditEvent = {
                            AuditService.logAction(
                                actorUid = user.uid,
                                actorRole = user.role,
                                actionType = "STAFF_SESSION_STARTED",
                                targetId = request.profileId,
                                outcome = "SUCCESS",
                                metadata = mapOf(
                                    "employeeId" to employeeId,
                                    "deviceId" to request.deviceId,
                                    "stationType" to stationType
                                )
                            )
                        }
                        
                        AuthResult.success(StaffAuthResponse(
                            sessionToken = sessionToken,
                            profileId = request.profileId,
                            employeeId = employeeId,
                            name = profileData["name"] as? String ?: "",
                            stationType = stationType,
                            expiresAt = sessionExpiry
                        ))
                    }.get()
                    
                    // Execute audit logging after transaction completes
                    auditEvent()
                    
                    when (result) {
                        is AuthResult.Success -> call.respond(HttpStatusCode.OK, result.data)
                        is AuthResult.Error -> call.respond(HttpStatusCode.Unauthorized, mapOf("error" to result.message))
                    }
                    
                } catch (e: Exception) {
                    println("[StaffAuth] Authentication error: ${e.message}")
                    e.printStackTrace()
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        mapOf("error" to "Authentication failed: ${e.message}")
                    )
                }
            }
            
            /**
             * Validate active session
             * 
             * POST /staff/validate-session
             * Body: {
             *   "profileId": "staff_profile_xyz",
             *   "sessionToken": "session_token",
             *   "deviceId": "device_identifier"
             * }
             * 
             * Returns profile information if session is valid
             */
            post("/validate-session") {
                val user = call.requireStaff() ?: return@post
                
                try {
                    val request = call.receive<ValidateSessionRequest>()
                    
                    val firestore = FirebaseAdmin.getFirestore()
                    val profileRef = firestore.collection("staff_profiles").document(request.profileId)
                    val snapshot = profileRef.get().get()
                    
                    if (!snapshot.exists()) {
                        return@post call.respond(
                            HttpStatusCode.NotFound,
                            mapOf("error" to "Profile not found")
                        )
                    }
                    
                    val profileData = snapshot.data ?: return@post call.respond(
                        HttpStatusCode.InternalServerError,
                        mapOf("error" to "Invalid profile data")
                    )
                    
                    // Verify station ownership
                    val stationUid = profileData["stationUid"] as? String
                    if (stationUid != user.uid) {
                        return@post call.respond(
                            HttpStatusCode.Forbidden,
                            mapOf("error" to "Unauthorized: Profile does not belong to your station")
                        )
                    }
                    
                    // Check session validity
                    val activeSessionToken = profileData["activeSessionToken"] as? String
                    val activeDeviceId = profileData["activeDeviceId"] as? String
                    val sessionExpiresAt = profileData["sessionExpiresAt"] as? com.google.cloud.Timestamp
                    val accountStatus = profileData["accountStatus"] as? String
                    
                    if (activeSessionToken != request.sessionToken) {
                        return@post call.respond(
                            HttpStatusCode.Unauthorized,
                            mapOf("error" to "Invalid session token")
                        )
                    }
                    
                    if (activeDeviceId != request.deviceId) {
                        return@post call.respond(
                            HttpStatusCode.Unauthorized,
                            mapOf("error" to "Session belongs to different device")
                        )
                    }
                    
                    if (sessionExpiresAt != null && sessionExpiresAt.toDate().time < System.currentTimeMillis()) {
                        return@post call.respond(
                            HttpStatusCode.Unauthorized,
                            mapOf("error" to "Session expired")
                        )
                    }
                    
                    if (accountStatus != "ACTIVE") {
                        return@post call.respond(
                            HttpStatusCode.Forbidden,
                            mapOf("error" to "Account is not active. Status: $accountStatus")
                        )
                    }
                    
                    // Update last activity
                    profileRef.update(mapOf(
                        "lastActivity" to FieldValue.serverTimestamp()
                    ))
                    
                    call.respond(HttpStatusCode.OK, mapOf(
                        "valid" to true,
                        "profileId" to request.profileId,
                        "employeeId" to (profileData["employeeId"] as? String ?: ""),
                        "name" to (profileData["name"] as? String ?: ""),
                        "stationType" to (profileData["stationType"] as? String ?: ""),
                        "expiresAt" to sessionExpiresAt?.toDate()?.time
                    ))
                    
                } catch (e: Exception) {
                    println("[StaffAuth] Session validation error: ${e.message}")
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        mapOf("error" to "Session validation failed: ${e.message}")
                    )
                }
            }
            
            /**
             * Release staff session (logout)
             * 
             * POST /staff/release-session
             * Body: {
             *   "profileId": "staff_profile_xyz",
             *   "sessionToken": "session_token"
             * }
             */
            post("/release-session") {
                val user = call.requireStaff() ?: return@post
                
                try {
                    val request = call.receive<ReleaseSessionRequest>()
                    
                    val firestore = FirebaseAdmin.getFirestore()
                    val profileRef = firestore.collection("staff_profiles").document(request.profileId)
                    
                    firestore.runTransaction { transaction ->
                        val snapshot = transaction.get(profileRef).get()
                        
                        if (snapshot.exists()) {
                            val profileData = snapshot.data
                            val stationUid = profileData?.get("stationUid") as? String
                            
                            // Verify ownership
                            if (stationUid == user.uid) {
                                // Clear session
                                transaction.update(profileRef, mapOf(
                                    "activeSessionToken" to null,
                                    "activeDeviceId" to null,
                                    "sessionStartedAt" to null,
                                    "sessionExpiresAt" to null,
                                    "lastActivity" to FieldValue.serverTimestamp()
                                ))
                                
                                // Mark session as ended
                                if (request.sessionToken != null) {
                                    val sessionRef = profileRef.collection("sessions").document(request.sessionToken)
                                    transaction.update(sessionRef, mapOf(
                                        "status" to "ENDED",
                                        "endedAt" to FieldValue.serverTimestamp()
                                    ))
                                }
                            }
                        }
                    }.get()
                    
                    call.respond(HttpStatusCode.OK, mapOf(
                        "success" to true,
                        "message" to "Session released successfully"
                    ))
                    
                } catch (e: Exception) {
                    println("[StaffAuth] Session release error: ${e.message}")
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        mapOf("error" to "Session release failed: ${e.message}")
                    )
                }
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
// DATA MODELS
// ═══════════════════════════════════════════════════════════════════════════════

@Serializable
data class StaffAuthRequest(
    val profileId: String,
    val pin: String,
    val deviceId: String
)

@Serializable
data class StaffAuthResponse(
    val sessionToken: String,
    val profileId: String,
    val employeeId: String,
    val name: String,
    val stationType: String,
    val expiresAt: Long
)

@Serializable
data class ValidateSessionRequest(
    val profileId: String,
    val sessionToken: String,
    val deviceId: String
)

@Serializable
data class ReleaseSessionRequest(
    val profileId: String,
    val sessionToken: String? = null
)

// Internal result type for transaction
private sealed class AuthResult<out T> {
    data class Success<T>(val data: T) : AuthResult<T>()
    data class Error(val message: String) : AuthResult<Nothing>()
    
    companion object {
        fun <T> success(data: T): AuthResult<T> = Success(data)
        fun error(message: String): AuthResult<Nothing> = Error(message)
    }
}
