package com.medkit.routing

import com.medkit.firebase.FirebaseAdmin
import com.medkit.services.AuditService
import com.medkit.auth.*
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable

/**
 * Admin routes for user and role management
 * 
 * SECURITY: All routes require Firebase ID token authentication with Super Admin role.
 * Uses Firebase Admin SDK for trusted operations.
 */
fun Route.adminRoutes() {
    
    // ═══════════════════════════════════════════════════════════════════════════
    // BOOTSTRAP ENDPOINT (ONE-TIME SETUP)
    // ═══════════════════════════════════════════════════════════════════════════
    // SECURITY: Fail-closed by default. Bootstrap is DISABLED unless explicitly enabled.
    // 
    // To enable bootstrap (development/initial setup only):
    // 1. Set BOOTSTRAP_ENABLED=true environment variable
    // 2. Set BOOTSTRAP_SECRET=<strong-random-secret> environment variable
    // 3. After first Super Admin provisioned, unset BOOTSTRAP_ENABLED
    // 
    // PRODUCTION: Use server-side Firebase CLI command instead:
    //   firebase auth:import --hash-algo=bcrypt users.json
    //   OR manually set custom claims via Firebase Console
    
    route("/admin") {
        post("/bootstrap") {
            try {
                // FAIL-CLOSED: Reject if not explicitly enabled
                val bootstrapEnabled = System.getenv("BOOTSTRAP_ENABLED")?.equals("true", ignoreCase = true) ?: false
                if (!bootstrapEnabled) {
                    println("[AdminRoutes] SECURITY: Bootstrap rejected - not enabled")
                    return@post call.respond(
                        HttpStatusCode.Forbidden,
                        mapOf(
                            "error" to "Bootstrap endpoint is disabled",
                            "message" to "Set BOOTSTRAP_ENABLED=true and BOOTSTRAP_SECRET to enable"
                        )
                    )
                }
                
                val request = call.receive<BootstrapRequest>()
                
                // REQUIRED: Bootstrap secret must be configured
                val bootstrapSecret = System.getenv("BOOTSTRAP_SECRET")
                if (bootstrapSecret.isNullOrEmpty()) {
                    println("[AdminRoutes] SECURITY: Bootstrap rejected - secret not configured")
                    return@post call.respond(
                        HttpStatusCode.Forbidden,
                        mapOf("error" to "Bootstrap secret not configured")
                    )
                }
                
                // REQUIRED: Secret must match
                if (request.secret != bootstrapSecret) {
                    println("[AdminRoutes] SECURITY: Bootstrap rejected - invalid secret")
                    AuditService.logAction(
                        actorUid = "ANONYMOUS",
                        actorRole = "NONE",
                        actionType = "BOOTSTRAP_UNAUTHORIZED_ATTEMPT",
                        targetId = request.email,
                        outcome = "REJECTED",
                        metadata = mapOf("reason" to "Invalid secret")
                    )
                    return@post call.respond(
                        HttpStatusCode.Forbidden,
                        mapOf("error" to "Invalid bootstrap secret")
                    )
                }
                
                // Find user by email
                val userRecord = FirebaseAdmin.getUserByEmail(request.email)
                
                // Check if already Super Admin
                val existingClaims = userRecord.customClaims
                val existingRole = existingClaims?.get("role") as? String
                if (existingRole == "SUPER_ADMIN") {
                    println("[AdminRoutes] BOOTSTRAP: User ${request.email} already has Super Admin role")
                    return@post call.respond(
                        HttpStatusCode.OK,
                        mapOf(
                            "success" to true,
                            "message" to "User already has Super Admin role",
                            "uid" to userRecord.uid,
                            "email" to userRecord.email
                        )
                    )
                }
                
                // Set Super Admin role
                FirebaseAdmin.setCustomClaims(userRecord.uid, mapOf("role" to "SUPER_ADMIN"))
                
                println("[AdminRoutes] BOOTSTRAP: Set Super Admin role for ${request.email} (${userRecord.uid})")
                
                // Log the bootstrap action
                AuditService.logRoleAssignment(
                    adminUid = "SYSTEM_BOOTSTRAP",
                    targetUid = userRecord.uid,
                    newRole = "SUPER_ADMIN",
                    previousRole = existingRole ?: "STUDENT"
                )
                
                call.respond(HttpStatusCode.OK, mapOf(
                    "success" to true,
                    "uid" to userRecord.uid,
                    "email" to userRecord.email,
                    "message" to "Super Admin role assigned successfully. DISABLE BOOTSTRAP_ENABLED now."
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
    
    // ═══════════════════════════════════════════════════════════════════════════
    // AUTHENTICATED ADMIN ROUTES
    // ═══════════════════════════════════════════════════════════════════════════
    // All routes below require Firebase authentication with Super Admin role
    
    authenticate("firebase-auth") {
        route("/admin") {
            
            /**
             * Set user role via Firebase custom claims
             * 
             * POST /admin/users/{uid}/role
             * Body: { "role": "GUARD" | "NURSE" | "SUPER_ADMIN" | "STUDENT" }
             * 
             * This is the TRUSTED mechanism for role assignment.
             * Custom claims are cryptographically signed and cannot be forged by clients.
             * 
             * SECURITY: Requires Super Admin authentication
             */
            post("/users/{uid}/role") {
                // Verify Super Admin role
                val admin = call.requireSuperAdmin() ?: return@post
                
                try {
                    val uid = call.parameters["uid"]
                        ?: return@post call.respond(
                            HttpStatusCode.BadRequest,
                            mapOf("error" to "Missing uid parameter")
                        )
                    
                    val request = call.receive<SetRoleRequest>()
                    
                    // Validate role
                    val validRoles = setOf("STUDENT", "GUARD", "NURSE", "SUPER_ADMIN")
                    if (request.role !in validRoles) {
                        return@post call.respond(
                            HttpStatusCode.BadRequest,
                            mapOf("error" to "Invalid role. Must be one of: ${validRoles.joinToString()}")
                        )
                    }
                    
                    // Prevent self-demotion from Super Admin
                    if (admin.uid == uid && admin.role == "SUPER_ADMIN" && request.role != "SUPER_ADMIN") {
                        return@post call.respond(
                            HttpStatusCode.BadRequest,
                            mapOf("error" to "Cannot demote yourself from Super Admin")
                        )
                    }
                    
                    // Get previous role for audit
                    val targetUser = FirebaseAdmin.getUserByUid(uid)
                    val previousRole = targetUser.customClaims?.get("role")?.toString() ?: "STUDENT"
                    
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
                        adminUid = admin.uid,
                        targetUid = uid,
                        newRole = request.role,
                        previousRole = previousRole
                    )
                    
                    call.respond(HttpStatusCode.OK, mapOf(
                        "success" to true,
                        "uid" to uid,
                        "role" to request.role,
                        "previousRole" to previousRole,
                        "performedBy" to admin.email,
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
             * 
             * SECURITY: Requires Super Admin authentication
             */
            get("/users/{uid}") {
                val admin = call.requireSuperAdmin() ?: return@get
                
                try {
                    val uid = call.parameters["uid"]
                        ?: return@get call.respond(
                            HttpStatusCode.BadRequest,
                            mapOf("error" to "Missing uid parameter")
                        )
                    
                    val userRecord = FirebaseAdmin.getUserByUid(uid)
                    
                    call.respond(HttpStatusCode.OK, mapOf(
                        "uid" to userRecord.uid,
                        "email" to userRecord.email,
                        "displayName" to userRecord.displayName,
                        "disabled" to userRecord.isDisabled,
                        "emailVerified" to userRecord.isEmailVerified,
                        "customClaims" to userRecord.customClaims,
                        "role" to (userRecord.customClaims?.get("role")?.toString() ?: "STUDENT"),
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
             * 
             * SECURITY: Requires Super Admin authentication
             */
            get("/users/email/{email}") {
                val admin = call.requireSuperAdmin() ?: return@get
                
                try {
                    val email = call.parameters["email"]
                        ?: return@get call.respond(
                            HttpStatusCode.BadRequest,
                            mapOf("error" to "Missing email parameter")
                        )
                    
                    val userRecord = FirebaseAdmin.getUserByEmail(email)
                    
                    call.respond(HttpStatusCode.OK, mapOf(
                        "uid" to userRecord.uid,
                        "email" to userRecord.email,
                        "displayName" to userRecord.displayName,
                        "disabled" to userRecord.isDisabled,
                        "emailVerified" to userRecord.isEmailVerified,
                        "customClaims" to userRecord.customClaims,
                        "role" to (userRecord.customClaims?.get("role")?.toString() ?: "STUDENT"),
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
             * Body (optional): { "reason": "Account violation" }
             * 
             * SECURITY: Requires Super Admin authentication
             */
            post("/users/{uid}/disable") {
                val admin = call.requireSuperAdmin() ?: return@post
                
                try {
                    val uid = call.parameters["uid"]
                        ?: return@post call.respond(
                            HttpStatusCode.BadRequest,
                            mapOf("error" to "Missing uid parameter")
                        )
                    
                    // Prevent self-disabling
                    if (admin.uid == uid) {
                        return@post call.respond(
                            HttpStatusCode.BadRequest,
                            mapOf("error" to "Cannot disable your own account")
                        )
                    }
                    
                    val body = runCatching { call.receive<Map<String, String>>() }.getOrNull()
                    val reason = body?.get("reason") ?: "Administrative action"
                    
                    FirebaseAdmin.disableUser(uid)
                    
                    // Log the action
                    AuditService.logAccountSuspension(
                        adminUid = admin.uid,
                        targetUid = uid,
                        reason = reason
                    )
                    
                    call.respond(HttpStatusCode.OK, mapOf(
                        "success" to true,
                        "uid" to uid,
                        "performedBy" to admin.email,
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
             * 
             * SECURITY: Requires Super Admin authentication
             */
            post("/users/{uid}/enable") {
                val admin = call.requireSuperAdmin() ?: return@post
                
                try {
                    val uid = call.parameters["uid"]
                        ?: return@post call.respond(
                            HttpStatusCode.BadRequest,
                            mapOf("error" to "Missing uid parameter")
                        )
                    
                    FirebaseAdmin.enableUser(uid)
                    
                    // Log the action
                    AuditService.logAction(
                        actorUid = admin.uid,
                        actorRole = admin.role,
                        actionType = "ACCOUNT_ENABLED",
                        targetId = uid,
                        outcome = "SUCCESS",
                        metadata = mapOf("performedBy" to (admin.email ?: admin.uid))
                    )
                    
                    call.respond(HttpStatusCode.OK, mapOf(
                        "success" to true,
                        "uid" to uid,
                        "performedBy" to admin.email,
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
        }
    }
}

@Serializable
data class SetRoleRequest(
    val role: String
)

@Serializable
data class BootstrapRequest(
    val email: String,
    val secret: String  // REQUIRED: Bootstrap secret for protection
)
