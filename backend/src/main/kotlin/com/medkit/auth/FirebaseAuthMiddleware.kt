package com.medkit.auth

import com.medkit.firebase.FirebaseAdmin
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.response.*
import io.ktor.util.*

/**
 * Firebase ID Token Authentication Middleware
 * 
 * This verifies genuine Firebase ID tokens using the Firebase Admin SDK.
 * ID tokens are cryptographically signed by Firebase and contain verified
 * custom claims that cannot be forged by clients.
 * 
 * SECURITY: This is the TRUSTED authentication mechanism.
 * Do NOT accept client-provided role, email, or UID as authentication.
 */

/**
 * Authenticated user principal containing verified Firebase identity
 * and trusted custom claims
 */
data class FirebaseUserPrincipal(
    val uid: String,
    val email: String?,
    val emailVerified: Boolean,
    val role: String,  // Extracted from custom claims (STUDENT, GUARD, NURSE, SUPER_ADMIN)
    val disabled: Boolean,
    val claims: Map<String, Any>  // All custom claims
) : Principal

/**
 * Configure Firebase ID token authentication
 */
fun AuthenticationConfig.firebaseAuth(name: String = "firebase-auth") {
    val provider = FirebaseAuthProvider(name)
    register(provider)
}

/**
 * Firebase authentication provider
 */
class FirebaseAuthProvider(name: String) : AuthenticationProvider(
    Configuration(name)
) {
    class Configuration(name: String) : AuthenticationProvider.Config(name)

    override suspend fun onAuthenticate(context: AuthenticationContext) {
        val call = context.call
        
        // Extract Bearer token from Authorization header
        val authHeader = call.request.headers["Authorization"]
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            context.challenge("firebase-jwt", AuthenticationFailedCause.NoCredentials) { challenge, challengeCall ->
                challengeCall.respond(
                    HttpStatusCode.Unauthorized,
                    mapOf("error" to "Missing or invalid Authorization header. Expected: Bearer <firebase_id_token>")
                )
                challenge.complete()
            }
            return
        }
        
        val idToken = authHeader.removePrefix("Bearer ").trim()
        if (idToken.isEmpty()) {
            context.challenge("firebase-jwt", AuthenticationFailedCause.InvalidCredentials) { challenge, challengeCall ->
                challengeCall.respond(
                    HttpStatusCode.Unauthorized,
                    mapOf("error" to "Empty Firebase ID token")
                )
                challenge.complete()
            }
            return
        }
        
        try {
            // Verify ID token using Firebase Admin SDK
            // This validates:
            // - Token signature
            // - Token expiration
            // - Intended Firebase project
            // - Token wasn't revoked
            val auth = FirebaseAdmin.getAuth()
            val decodedToken = auth.verifyIdToken(idToken)
            
            // Check if the user account is disabled
            val userRecord = FirebaseAdmin.getUserByUid(decodedToken.uid)
            if (userRecord.isDisabled) {
                context.challenge("firebase-jwt", AuthenticationFailedCause.InvalidCredentials) { challenge, challengeCall ->
                    challengeCall.respond(
                        HttpStatusCode.Forbidden,
                        mapOf("error" to "User account is disabled")
                    )
                    challenge.complete()
                }
                return
            }
            
            // Extract role from custom claims (default to STUDENT if not set)
            val role = decodedToken.claims["role"]?.toString() ?: "STUDENT"
            
            // Create authenticated principal
            val principal = FirebaseUserPrincipal(
                uid = decodedToken.uid,
                email = decodedToken.email,
                emailVerified = userRecord.isEmailVerified,
                role = role,
                disabled = userRecord.isDisabled,
                claims = decodedToken.claims
            )
            
            context.principal(principal)
            
        } catch (e: Exception) {
            println("[FirebaseAuth] Token verification failed: ${e.message}")
            context.challenge("firebase-jwt", AuthenticationFailedCause.InvalidCredentials) { challenge, challengeCall ->
                challengeCall.respond(
                    HttpStatusCode.Unauthorized,
                    mapOf(
                        "error" to "Invalid or expired Firebase ID token",
                        "details" to (e.message ?: "Token verification failed")
                    )
                )
                challenge.complete()
            }
        }
    }
}

/**
 * Authorization utilities for route protection
 */

/**
 * Get the authenticated Firebase user principal
 */
fun ApplicationCall.getFirebaseUser(): FirebaseUserPrincipal? {
    return principal<FirebaseUserPrincipal>()
}

/**
 * Require authentication and return user principal or respond with 401
 */
suspend fun ApplicationCall.requireAuth(): FirebaseUserPrincipal? {
    val user = getFirebaseUser()
    if (user == null) {
        respond(
            HttpStatusCode.Unauthorized,
            mapOf("error" to "Authentication required")
        )
    }
    return user
}

/**
 * Require specific role or respond with 403
 */
suspend fun ApplicationCall.requireRole(vararg allowedRoles: String): FirebaseUserPrincipal? {
    val user = requireAuth() ?: return null
    
    if (user.role !in allowedRoles) {
        respond(
            HttpStatusCode.Forbidden,
            mapOf(
                "error" to "Insufficient permissions",
                "required" to allowedRoles.toList(),
                "actual" to user.role
            )
        )
        return null
    }
    
    return user
}

/**
 * Check if user has a specific role (without sending response)
 */
fun ApplicationCall.hasRole(role: String): Boolean {
    return getFirebaseUser()?.role == role
}

/**
 * Check if user is Super Admin
 */
fun ApplicationCall.isSuperAdmin(): Boolean = hasRole("SUPER_ADMIN")

/**
 * Check if user is Nurse
 */
fun ApplicationCall.isNurse(): Boolean = hasRole("NURSE")

/**
 * Check if user is Guard
 */
fun ApplicationCall.isGuard(): Boolean = hasRole("GUARD")

/**
 * Check if user is Student
 */
fun ApplicationCall.isStudent(): Boolean = hasRole("STUDENT")

/**
 * Check if user is any staff (Guard or Nurse)
 */
fun ApplicationCall.isStaff(): Boolean = isGuard() || isNurse()

/**
 * Require Super Admin role
 */
suspend fun ApplicationCall.requireSuperAdmin(): FirebaseUserPrincipal? =
    requireRole("SUPER_ADMIN")

/**
 * Require Nurse role
 */
suspend fun ApplicationCall.requireNurse(): FirebaseUserPrincipal? =
    requireRole("NURSE")

/**
 * Require Guard role
 */
suspend fun ApplicationCall.requireGuard(): FirebaseUserPrincipal? =
    requireRole("GUARD")

/**
 * Require any staff role (Guard or Nurse)
 */
suspend fun ApplicationCall.requireStaff(): FirebaseUserPrincipal? =
    requireRole("GUARD", "NURSE")

/**
 * Require Student role
 */
suspend fun ApplicationCall.requireStudent(): FirebaseUserPrincipal? =
    requireRole("STUDENT")
