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

/**
 * Staff Management Routes
 * 
 * Handles staff profile management, PIN recovery, and administrative operations
 * 
 * SECURITY:
 * - Profile creation: Super Admin only
 * - PIN recovery requests: Authenticated staff
 * - PIN recovery approval: Super Admin only
 * - PIN never transmitted or stored in plaintext
 */
fun Route.staffManagementRoutes() {
    
    authenticate("firebase-auth") {
        route("/staff") {
            
            /**
             * Get staff profiles for authenticated station
             * 
             * GET /staff/profiles
             * 
             * Returns all staff profiles belonging to the authenticated station account
             * 
             * SECURITY: Requires Guard or Nurse station authentication
             */
            get("/profiles") {
                val user = call.requireStaff() ?: return@get
                
                try {
                    val firestore = FirebaseAdmin.getFirestore()
                    val snapshot = firestore.collection("staff_profiles")
                        .whereEqualTo("stationUid", user.uid)
                        .get()
                        .get()
                    
                    val profiles = snapshot.documents.mapNotNull { doc ->
                        val data = doc.data ?: return@mapNotNull null
                        
                        mapOf(
                            "profileId" to doc.id,
                            "employeeId" to (data["employeeId"] as? String ?: ""),
                            "name" to (data["name"] as? String ?: ""),
                            "stationType" to (data["stationType"] as? String ?: ""),
                            "accountStatus" to (data["accountStatus"] as? String ?: "PENDING"),
                            "hasPIN" to (data["pinHash"] != null),
                            "lastActivity" to data["lastActivity"],
                            "isActiveSession" to (data["activeSessionToken"] != null)
                        )
                    }
                    
                    call.respond(HttpStatusCode.OK, mapOf(
                        "profiles" to profiles,
                        "count" to profiles.size
                    ))
                    
                } catch (e: Exception) {
                    println("[StaffManagement] Error fetching profiles: ${e.message}")
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        mapOf("error" to "Failed to fetch profiles: ${e.message}")
                    )
                }
            }
            
            /**
             * Request PIN reset
             * 
             * POST /staff/request-pin-reset
             * Body: {
             *   "profileId": "staff_profile_xyz",
             *   "reason": "Forgot PIN"
             * }
             * 
             * Creates a pending recovery request for Super Admin approval
             * 
             * SECURITY: Requires authenticated staff, prevents duplicate requests
             */
            post("/request-pin-reset") {
                val user = call.requireStaff() ?: return@post
                
                try {
                    val request = call.receive<PinResetRequestCreate>()
                    
                    val firestore = FirebaseAdmin.getFirestore()
                    
                    // Verify profile exists and belongs to this station
                    val profileRef = firestore.collection("staff_profiles").document(request.profileId)
                    val profileSnapshot = profileRef.get().get()
                    
                    if (!profileSnapshot.exists()) {
                        return@post call.respond(
                            HttpStatusCode.NotFound,
                            mapOf("error" to "Staff profile not found")
                        )
                    }
                    
                    val profileData = profileSnapshot.data ?: return@post call.respond(
                        HttpStatusCode.InternalServerError,
                        mapOf("error" to "Invalid profile data")
                    )
                    
                    val stationUid = profileData["stationUid"] as? String
                    if (stationUid != user.uid) {
                        return@post call.respond(
                            HttpStatusCode.Forbidden,
                            mapOf("error" to "Unauthorized: Profile does not belong to your station")
                        )
                    }
                    
                    // Check for existing pending request
                    val existingRequests = firestore.collection("pin_reset_requests")
                        .whereEqualTo("profileId", request.profileId)
                        .whereEqualTo("status", "PENDING")
                        .get()
                        .get()
                    
                    if (!existingRequests.isEmpty) {
                        return@post call.respond(
                            HttpStatusCode.Conflict,
                            mapOf("error" to "A pending PIN reset request already exists for this profile")
                        )
                    }
                    
                    // Create recovery request
                    val requestId = UUID.randomUUID().toString()
                    val recoveryRequest = mapOf(
                        "requestId" to requestId,
                        "profileId" to request.profileId,
                        "employeeId" to (profileData["employeeId"] as? String ?: ""),
                        "staffName" to (profileData["name"] as? String ?: ""),
                        "stationType" to (profileData["stationType"] as? String ?: ""),
                        "stationUid" to stationUid,
                        "reason" to request.reason,
                        "status" to "PENDING",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    
                    firestore.collection("pin_reset_requests")
                        .document(requestId)
                        .set(recoveryRequest)
                        .get()
                    
                    // Log the request
                    AuditService.logPinResetRequest(
                        staffUid = stationUid,
                        staffRole = user.role,
                        requestId = requestId
                    )
                    
                    call.respond(HttpStatusCode.OK, mapOf(
                        "success" to true,
                        "requestId" to requestId,
                        "message" to "PIN reset request submitted successfully. Awaiting administrator approval."
                    ))
                    
                } catch (e: Exception) {
                    println("[StaffManagement] PIN reset request error: ${e.message}")
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        mapOf("error" to "Failed to create PIN reset request: ${e.message}")
                    )
                }
            }
            
            /**
             * Get PIN reset requests (for status checking)
             * 
             * GET /staff/pin-reset-requests
             * 
             * Returns PIN reset requests for the authenticated station
             */
            get("/pin-reset-requests") {
                val user = call.requireStaff() ?: return@get
                
                try {
                    val firestore = FirebaseAdmin.getFirestore()
                    val snapshot = firestore.collection("pin_reset_requests")
                        .whereEqualTo("stationUid", user.uid)
                        .get()
                        .get()
                    
                    val requests = snapshot.documents.mapNotNull { doc ->
                        val data = doc.data ?: return@mapNotNull null
                        
                        // Don't expose sensitive data
                        mapOf(
                            "requestId" to doc.id,
                            "profileId" to (data["profileId"] as? String ?: ""),
                            "staffName" to (data["staffName"] as? String ?: ""),
                            "reason" to (data["reason"] as? String ?: ""),
                            "status" to (data["status"] as? String ?: "PENDING"),
                            "createdAt" to data["createdAt"],
                            "updatedAt" to data["updatedAt"]
                        )
                    }
                    
                    call.respond(HttpStatusCode.OK, mapOf(
                        "requests" to requests,
                        "count" to requests.size
                    ))
                    
                } catch (e: Exception) {
                    println("[StaffManagement] Error fetching PIN reset requests: ${e.message}")
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        mapOf("error" to "Failed to fetch requests: ${e.message}")
                    )
                }
            }
        }
        
        // ═══════════════════════════════════════════════════════════════════════════
        // SUPER ADMIN ROUTES
        // ═══════════════════════════════════════════════════════════════════════════
        
        route("/admin/staff") {
            
            /**
             * Get all staff profiles (Super Admin oversight)
             * 
             * GET /admin/staff/profiles
             * 
             * SECURITY: Requires Super Admin authentication
             */
            get("/profiles") {
                val admin = call.requireSuperAdmin() ?: return@get
                
                try {
                    val firestore = FirebaseAdmin.getFirestore()
                    val snapshot = firestore.collection("staff_profiles")
                        .get()
                        .get()
                    
                    val profiles = snapshot.documents.mapNotNull { doc ->
                        val data = doc.data ?: return@mapNotNull null
                        
                        mapOf(
                            "profileId" to doc.id,
                            "employeeId" to (data["employeeId"] as? String ?: ""),
                            "name" to (data["name"] as? String ?: ""),
                            "stationType" to (data["stationType"] as? String ?: ""),
                            "stationUid" to (data["stationUid"] as? String ?: ""),
                            "accountStatus" to (data["accountStatus"] as? String ?: "PENDING"),
                            "hasPIN" to (data["pinHash"] != null),
                            "lastActivity" to data["lastActivity"],
                            "isActiveSession" to (data["activeSessionToken"] != null),
                            "createdAt" to data["createdAt"]
                        )
                    }
                    
                    call.respond(HttpStatusCode.OK, mapOf(
                        "profiles" to profiles,
                        "count" to profiles.size
                    ))
                    
                } catch (e: Exception) {
                    println("[StaffManagement] Error fetching all profiles: ${e.message}")
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        mapOf("error" to "Failed to fetch profiles: ${e.message}")
                    )
                }
            }
            
            /**
             * Create staff profile
             * 
             * POST /admin/staff/profiles
             * Body: {
             *   "employeeId": "EMP-12345",
             *   "name": "Juan Dela Cruz",
             *   "stationType": "GUARD" | "NURSE",
             *   "stationUid": "firebase_station_uid",
             *   "initialPIN": "1234"
             * }
             * 
             * SECURITY: Requires Super Admin authentication
             */
            post("/profiles") {
                val admin = call.requireSuperAdmin() ?: return@post
                
                try {
                    val request = call.receive<CreateStaffProfileRequest>()
                    
                    // Validate station type
                    if (request.stationType !in setOf("GUARD", "NURSE")) {
                        return@post call.respond(
                            HttpStatusCode.BadRequest,
                            mapOf("error" to "stationType must be GUARD or NURSE")
                        )
                    }
                    
                    // Validate PIN
                    if (request.initialPIN.length != 4 || !request.initialPIN.all { it.isDigit() }) {
                        return@post call.respond(
                            HttpStatusCode.BadRequest,
                            mapOf("error" to "initialPIN must be exactly 4 digits")
                        )
                    }
                    
                    val firestore = FirebaseAdmin.getFirestore()
                    
                    // Check for duplicate employee ID
                    val existingProfiles = firestore.collection("staff_profiles")
                        .whereEqualTo("employeeId", request.employeeId)
                        .get()
                        .get()
                    
                    if (!existingProfiles.isEmpty) {
                        return@post call.respond(
                            HttpStatusCode.Conflict,
                            mapOf("error" to "Employee ID already exists")
                        )
                    }
                    
                    // Verify station account exists and has correct role
                    val stationUser = FirebaseAdmin.getUserByUid(request.stationUid)
                    val stationRole = stationUser.customClaims?.get("role")?.toString()
                    
                    if (stationRole != request.stationType) {
                        return@post call.respond(
                            HttpStatusCode.BadRequest,
                            mapOf(
                                "error" to "Station account role ($stationRole) does not match profile type (${request.stationType})"
                            )
                        )
                    }
                    
                    // Hash PIN using BCrypt
                    val pinHash = BCrypt.hashpw(request.initialPIN, BCrypt.gensalt(12))
                    
                    // Create profile
                    val profileId = UUID.randomUUID().toString()
                    val profile = mapOf(
                        "profileId" to profileId,
                        "employeeId" to request.employeeId,
                        "name" to request.name,
                        "stationType" to request.stationType,
                        "stationUid" to request.stationUid,
                        "pinHash" to pinHash,
                        "accountStatus" to "ACTIVE",
                        "failedAttempts" to 0,
                        "lockoutUntil" to null,
                        "lockoutCycleCount" to 0,
                        "activeSessionToken" to null,
                        "activeDeviceId" to null,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "createdBy" to admin.uid,
                        "lastActivity" to FieldValue.serverTimestamp()
                    )
                    
                    firestore.collection("staff_profiles")
                        .document(profileId)
                        .set(profile)
                        .get()
                    
                    // Log profile creation
                    AuditService.logAction(
                        actorUid = admin.uid,
                        actorRole = admin.role,
                        actionType = "STAFF_PROFILE_CREATED",
                        targetId = profileId,
                        outcome = "SUCCESS",
                        metadata = mapOf(
                            "employeeId" to request.employeeId,
                            "stationType" to request.stationType
                        )
                    )
                    
                    call.respond(HttpStatusCode.Created, mapOf(
                        "success" to true,
                        "profileId" to profileId,
                        "employeeId" to request.employeeId,
                        "message" to "Staff profile created successfully"
                    ))
                    
                } catch (e: Exception) {
                    println("[StaffManagement] Profile creation error: ${e.message}")
                    e.printStackTrace()
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        mapOf("error" to "Failed to create staff profile: ${e.message}")
                    )
                }
            }
            
            /**
             * Get all PIN reset requests (Super Admin oversight)
             * 
             * GET /admin/staff/pin-reset-requests
             * 
             * SECURITY: Requires Super Admin authentication
             */
            get("/pin-reset-requests") {
                val admin = call.requireSuperAdmin() ?: return@get
                
                try {
                    val firestore = FirebaseAdmin.getFirestore()
                    val snapshot = firestore.collection("pin_reset_requests")
                        .get()
                        .get()
                    
                    val requests = snapshot.documents.mapNotNull { doc ->
                        val data = doc.data ?: return@mapNotNull null
                        
                        mapOf(
                            "requestId" to doc.id,
                            "profileId" to (data["profileId"] as? String ?: ""),
                            "employeeId" to (data["employeeId"] as? String ?: ""),
                            "staffName" to (data["staffName"] as? String ?: ""),
                            "stationType" to (data["stationType"] as? String ?: ""),
                            "reason" to (data["reason"] as? String ?: ""),
                            "status" to (data["status"] as? String ?: "PENDING"),
                            "createdAt" to data["createdAt"],
                            "updatedAt" to data["updatedAt"],
                            "approvedBy" to data["approvedBy"],
                            "approvedAt" to data["approvedAt"]
                        )
                    }
                    
                    call.respond(HttpStatusCode.OK, mapOf(
                        "requests" to requests,
                        "count" to requests.size
                    ))
                    
                } catch (e: Exception) {
                    println("[StaffManagement] Error fetching PIN reset requests: ${e.message}")
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        mapOf("error" to "Failed to fetch requests: ${e.message}")
                    )
                }
            }
            
            /**
             * Approve PIN reset request and set new PIN
             * 
             * POST /admin/staff/pin-reset-requests/{requestId}/approve
             * Body: {
             *   "newPIN": "5678"
             * }
             * 
             * SECURITY: Requires Super Admin authentication
             */
            post("/pin-reset-requests/{requestId}/approve") {
                val admin = call.requireSuperAdmin() ?: return@post
                
                try {
                    val requestId = call.parameters["requestId"]
                        ?: return@post call.respond(
                            HttpStatusCode.BadRequest,
                            mapOf("error" to "Missing requestId parameter")
                        )
                    
                    val body = call.receive<PinResetApprovalRequest>()
                    
                    // Validate new PIN
                    if (body.newPIN.length != 4 || !body.newPIN.all { it.isDigit() }) {
                        return@post call.respond(
                            HttpStatusCode.BadRequest,
                            mapOf("error" to "newPIN must be exactly 4 digits")
                        )
                    }
                    
                    val firestore = FirebaseAdmin.getFirestore()
                    
                    // Execute as transaction
                    val result = firestore.runTransaction { transaction ->
                        // Get request
                        val requestRef = firestore.collection("pin_reset_requests").document(requestId)
                        val requestSnapshot = transaction.get(requestRef).get()
                        
                        if (!requestSnapshot.exists()) {
                            return@runTransaction mapOf("error" to "PIN reset request not found")
                        }
                        
                        val requestData = requestSnapshot.data!!
                        val status = requestData["status"] as? String
                        
                        if (status != "PENDING") {
                            return@runTransaction mapOf("error" to "Request is not pending. Current status: $status")
                        }
                        
                        val profileId = requestData["profileId"] as String
                        
                        // Hash new PIN
                        val newPinHash = BCrypt.hashpw(body.newPIN, BCrypt.gensalt(12))
                        
                        // Update profile with new PIN
                        val profileRef = firestore.collection("staff_profiles").document(profileId)
                        transaction.update(profileRef, mapOf(
                            "pinHash" to newPinHash,
                            "failedAttempts" to 0,
                            "lockoutUntil" to null,
                            "lockoutCycleCount" to 0,
                            "lastActivity" to FieldValue.serverTimestamp()
                        ))
                        
                        // Update request status
                        transaction.update(requestRef, mapOf(
                            "status" to "APPROVED",
                            "approvedBy" to admin.uid,
                            "approvedByEmail" to admin.email,
                            "approvedAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        ))
                        
                        mapOf("success" to true, "profileId" to profileId)
                    }.get()
                    
                    if (result.containsKey("error")) {
                        return@post call.respond(
                            HttpStatusCode.BadRequest,
                            result
                        )
                    }
                    
                    // Log the approval
                    AuditService.logPinResetApproval(
                        adminUid = admin.uid,
                        requestId = requestId,
                        targetStaffUid = result["profileId"] as String,
                        approved = true
                    )
                    
                    call.respond(HttpStatusCode.OK, mapOf(
                        "success" to true,
                        "requestId" to requestId,
                        "message" to "PIN reset approved and new PIN set successfully"
                    ))
                    
                } catch (e: Exception) {
                    println("[StaffManagement] PIN reset approval error: ${e.message}")
                    e.printStackTrace()
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        mapOf("error" to "Failed to approve PIN reset: ${e.message}")
                    )
                }
            }
            
            /**
             * Reject PIN reset request
             * 
             * POST /admin/staff/pin-reset-requests/{requestId}/reject
             * Body (optional): {
             *   "reason": "Invalid request"
             * }
             * 
             * SECURITY: Requires Super Admin authentication
             */
            post("/pin-reset-requests/{requestId}/reject") {
                val admin = call.requireSuperAdmin() ?: return@post
                
                try {
                    val requestId = call.parameters["requestId"]
                        ?: return@post call.respond(
                            HttpStatusCode.BadRequest,
                            mapOf("error" to "Missing requestId parameter")
                        )
                    
                    val body = runCatching { call.receive<Map<String, String>>() }.getOrNull()
                    val reason = body?.get("reason") ?: "Rejected by administrator"
                    
                    val firestore = FirebaseAdmin.getFirestore()
                    val requestRef = firestore.collection("pin_reset_requests").document(requestId)
                    
                    requestRef.update(mapOf(
                        "status" to "REJECTED",
                        "rejectedBy" to admin.uid,
                        "rejectedByEmail" to admin.email,
                        "rejectionReason" to reason,
                        "rejectedAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )).get()
                    
                    // Log the rejection
                    AuditService.logPinResetApproval(
                        adminUid = admin.uid,
                        requestId = requestId,
                        targetStaffUid = requestId,  // Use requestId as placeholder
                        approved = false
                    )
                    
                    call.respond(HttpStatusCode.OK, mapOf(
                        "success" to true,
                        "requestId" to requestId,
                        "message" to "PIN reset request rejected"
                    ))
                    
                } catch (e: Exception) {
                    println("[StaffManagement] PIN reset rejection error: ${e.message}")
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        mapOf("error" to "Failed to reject PIN reset: ${e.message}")
                    )
                }
            }
            
            /**
             * Suspend staff account
             * 
             * POST /admin/staff/profiles/{profileId}/suspend
             * Body (optional): {
             *   "reason": "Policy violation"
             * }
             * 
             * SECURITY: Requires Super Admin authentication
             */
            post("/profiles/{profileId}/suspend") {
                val admin = call.requireSuperAdmin() ?: return@post
                
                try {
                    val profileId = call.parameters["profileId"]
                        ?: return@post call.respond(
                            HttpStatusCode.BadRequest,
                            mapOf("error" to "Missing profileId parameter")
                        )
                    
                    val body = runCatching { call.receive<Map<String, String>>() }.getOrNull()
                    val reason = body?.get("reason") ?: "Administrative action"
                    
                    val firestore = FirebaseAdmin.getFirestore()
                    val profileRef = firestore.collection("staff_profiles").document(profileId)
                    
                    // Update profile status and clear active session
                    profileRef.update(mapOf(
                        "accountStatus" to "SUSPENDED",
                        "suspendedBy" to admin.uid,
                        "suspendedAt" to FieldValue.serverTimestamp(),
                        "suspensionReason" to reason,
                        "activeSessionToken" to null,
                        "activeDeviceId" to null,
                        "lastActivity" to FieldValue.serverTimestamp()
                    )).get()
                    
                    // Log the suspension
                    AuditService.logAction(
                        actorUid = admin.uid,
                        actorRole = admin.role,
                        actionType = "STAFF_ACCOUNT_SUSPENDED",
                        targetId = profileId,
                        outcome = "SUCCESS",
                        metadata = mapOf("reason" to reason)
                    )
                    
                    call.respond(HttpStatusCode.OK, mapOf(
                        "success" to true,
                        "profileId" to profileId,
                        "message" to "Staff account suspended successfully"
                    ))
                    
                } catch (e: Exception) {
                    println("[StaffManagement] Account suspension error: ${e.message}")
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        mapOf("error" to "Failed to suspend account: ${e.message}")
                    )
                }
            }
            
            /**
             * Reactivate staff account
             * 
             * POST /admin/staff/profiles/{profileId}/reactivate
             * 
             * SECURITY: Requires Super Admin authentication
             */
            post("/profiles/{profileId}/reactivate") {
                val admin = call.requireSuperAdmin() ?: return@post
                
                try {
                    val profileId = call.parameters["profileId"]
                        ?: return@post call.respond(
                            HttpStatusCode.BadRequest,
                            mapOf("error" to "Missing profileId parameter")
                        )
                    
                    val firestore = FirebaseAdmin.getFirestore()
                    val profileRef = firestore.collection("staff_profiles").document(profileId)
                    
                    profileRef.update(mapOf(
                        "accountStatus" to "ACTIVE",
                        "reactivatedBy" to admin.uid,
                        "reactivatedAt" to FieldValue.serverTimestamp(),
                        "lastActivity" to FieldValue.serverTimestamp()
                    )).get()
                    
                    // Log the reactivation
                    AuditService.logAction(
                        actorUid = admin.uid,
                        actorRole = admin.role,
                        actionType = "STAFF_ACCOUNT_REACTIVATED",
                        targetId = profileId,
                        outcome = "SUCCESS",
                        metadata = emptyMap()
                    )
                    
                    call.respond(HttpStatusCode.OK, mapOf(
                        "success" to true,
                        "profileId" to profileId,
                        "message" to "Staff account reactivated successfully"
                    ))
                    
                } catch (e: Exception) {
                    println("[StaffManagement] Account reactivation error: ${e.message}")
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        mapOf("error" to "Failed to reactivate account: ${e.message}")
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
data class PinResetRequestCreate(
    val profileId: String,
    val reason: String
)

@Serializable
data class CreateStaffProfileRequest(
    val employeeId: String,
    val name: String,
    val stationType: String,
    val stationUid: String,
    val initialPIN: String
)

@Serializable
data class PinResetApprovalRequest(
    val newPIN: String
)
