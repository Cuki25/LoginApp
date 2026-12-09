package com.medkit.routing

import com.medkit.firebase.FirebaseAdmin
import com.medkit.services.AuditService
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable

/**
 * Admin routes for user and role management
 * 
 * These endpoints require Super Admin authentication and use
 * Firebase Admin SDK to perform trusted operations.
 */
fun Route.adminRoutes() {
    
    route("/admin") {
        
        /**
         * Set user role via Firebase custom claims
         * 
         * POST /admin/users/{uid}/role
         * Body: { "role": "GUARD" | "NURSE" | "SUPER_ADMIN" | "STUDENT" }
         * 
         * This is the TRUSTED mechanism for role assignment.
         * Custom claims are cryptographically signed and cannot be forged by clients.
         */
        post("/users/{uid}/role") {
            try {
                val uid = call.parameters["uid"]
                    ?: return@post call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Missing uid parameter"))
                
                val request = call.receive<SetRoleRequest>()
                
                // Validate role
                val validRoles = setOf("STUDENT", "GUARD", "NURSE", "SUPER_ADMIN")
                if (request.role !in validRoles) {
                    return@post call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("error" to "Invalid role. Must be one of: ${validRoles.joinToString()}")
                    )
                }
                
                // TODO: Verify caller is Super Admin (read from JWT token)
                // For now, this endpoint is unprotected for bootstrap purposes
                
                // Set custom claims
                val claims = if (request.role == "STUDENT") {
                    // Students have no custom claims (default role)
                    emptyMap()
                } else {
                    mapOf("role" to request.role)
                }
                
                FirebaseAdmin.setCustomClaims(uid, claims)
                
                // Log to audit
                AuditService.logRoleAssignment(
                    adminUid = "BOOTSTRAP",  // TODO: Get from JWT token
                    targetUid = uid,
                    newRole = request.role,
                    previousRole = "STUDENT"
                )
                
                call.respond(HttpStatusCode.OK, mapOf(
                    "success" to true,
                    "uid" to uid,
                    "role" to request.role,
                    "message" to "Role assigned successfully. User must refresh their token to see changes."
                ))
                
            } catch (e: Exception) {
                println("[AdminRoutes] Error setting role: ${e.message}")
                call.respond(
                    HttpStatusCode.InternalServerError,
                    mapOf("error" to "Failed to set role: ${e.message}")
                )
            }
        }
        
        /**
         * Get user information including custom claims
         * 
         * GET /admin/users/{uid}
         */
        get("/users/{uid}") {
            try {
                val uid = call.parameters["uid"]
                    ?: return@get call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Missing uid parameter"))
                
                // TODO: Verify caller is Super Admin
                
                val userRecord = FirebaseAdmin.getUserByUid(uid)
                
                call.respond(HttpStatusCode.OK, mapOf(
                    "uid" to userRecord.uid,
                    "email" to userRecord.email,
                    "displayName" to userRecord.displayName,
                    "disabled" to userRecord.isDisabled,
                    "emailVerified" to userRecord.isEmailVerified,
                    "customClaims" to userRecord.customClaims,
                    "creationTimestamp" to userRecord.userMetadata.creationTimestamp,
                    "lastSignInTimestamp" to userRecord.userMetadata.lastSignInTimestamp
                ))
                
            } catch (e: Exception) {
                println("[AdminRoutes] Error getting user: ${e.message}")
                call.respond(
                    HttpStatusCode.InternalServerError,
                    mapOf("error" to "Failed to get user: ${e.message}")
                )
            }
        }
        
        /**
         * Get user by email
         * 
         * GET /admin/users/email/{email}
         */
        get("/users/email/{email}") {
            try {
                val email = call.parameters["email"]
                    ?: return@get call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Missing email parameter"))
                
                // TODO: Verify caller is Super Admin
                
                val userRecord = FirebaseAdmin.getUserByEmail(email)
                
                call.respond(HttpStatusCode.OK, mapOf(
                    "uid" to userRecord.uid,
                    "email" to userRecord.email,
                    "displayName" to userRecord.displayName,
                    "disabled" to userRecord.isDisabled,
                    "emailVerified" to userRecord.isEmailVerified,
                    "customClaims" to userRecord.customClaims,
                    "creationTimestamp" to userRecord.userMetadata.creationTimestamp,
                    "lastSignInTimestamp" to userRecord.userMetadata.lastSignInTimestamp
                ))
                
            } catch (e: Exception) {
                println("[AdminRoutes] Error getting user by email: ${e.message}")
                call.respond(
                    HttpStatusCode.NotFound,
                    mapOf("error" to "User not found: ${e.message}")
                )
            }
        }
        
        /**
         * Disable user account
         * 
         * POST /admin/users/{uid}/disable
         */
        post("/users/{uid}/disable") {
            try {
                val uid = call.parameters["uid"]
                    ?: return@post call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Missing uid parameter"))
                
                // TODO: Verify caller is Super Admin
                
                FirebaseAdmin.disableUser(uid)
                
                call.respond(HttpStatusCode.OK, mapOf(
                    "success" to true,
                    "uid" to uid,
                    "message" to "User account disabled successfully"
                ))
                
            } catch (e: Exception) {
                println("[AdminRoutes] Error disabling user: ${e.message}")
                call.respond(
                    HttpStatusCode.InternalServerError,
                    mapOf("error" to "Failed to disable user: ${e.message}")
                )
            }
        }
        
        /**
         * Enable user account
         * 
         * POST /admin/users/{uid}/enable
         */
        post("/users/{uid}/enable") {
            try {
                val uid = call.parameters["uid"]
                    ?: return@post call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Missing uid parameter"))
                
                // TODO: Verify caller is Super Admin
                
                FirebaseAdmin.enableUser(uid)
                
                call.respond(HttpStatusCode.OK, mapOf(
                    "success" to true,
                    "uid" to uid,
                    "message" to "User account enabled successfully"
                ))
                
            } catch (e: Exception) {
                println("[AdminRoutes] Error enabling user: ${e.message}")
                call.respond(
                    HttpStatusCode.InternalServerError,
                    mapOf("error" to "Failed to enable user: ${e.message}")
                )
            }
        }
        
        /**
         * Bootstrap first Super Admin
         * 
         * POST /admin/bootstrap
         * Body: { "email": "admin@example.com" }
         * 
         * This endpoint should only be used during initial setup.
         * In production, it should be disabled or protected by a secret token.
         */
        post("/bootstrap") {
            try {
                val request = call.receive<BootstrapRequest>()
                
                // TODO: Add protection mechanism (one-time token, IP whitelist, etc.)
                
                // Find user by email
                val userRecord = FirebaseAdmin.getUserByEmail(request.email)
                
                // Set Super Admin role
                FirebaseAdmin.setCustomClaims(userRecord.uid, mapOf("role" to "SUPER_ADMIN"))
                
                println("[AdminRoutes] BOOTSTRAP: Set Super Admin role for ${request.email} (${userRecord.uid})")
                
                call.respond(HttpStatusCode.OK, mapOf(
                    "success" to true,
                    "uid" to userRecord.uid,
                    "email" to userRecord.email,
                    "message" to "Super Admin role assigned successfully"
                ))
                
            } catch (e: Exception) {
                println("[AdminRoutes] Bootstrap error: ${e.message}")
                call.respond(
                    HttpStatusCode.InternalServerError,
                    mapOf("error" to "Bootstrap failed: ${e.message}")
                )
            }
        }
    }
}

@Serializable
data class SetRoleRequest(
    val role: String
)

@Serializable
data class BootstrapRequest(
    val email: String
)
