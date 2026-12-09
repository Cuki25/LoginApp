package com.medkit.services

import com.google.cloud.firestore.FieldValue
import com.medkit.firebase.FirebaseAdmin
import java.util.UUID

/**
 * Audit logging service for security-sensitive operations
 * 
 * This service generates TRUSTED audit entries that cannot be forged by clients.
 * All entries are created server-side with verified actor identities.
 */
object AuditService {
    
    /**
     * Log an action to the audit trail
     * 
     * @param actorUid Firebase Auth UID of the user performing the action
     * @param actorRole Role from custom claims (STUDENT, GUARD, NURSE, SUPER_ADMIN)
     * @param actionType Type of action (e.g., "ROLE_ASSIGNED", "PIN_RESET_APPROVED")
     * @param targetId Identifier of the target resource (user UID, incident ID, etc.)
     * @param outcome Success or failure of the action
     * @param metadata Additional context data (sanitized - no credentials)
     */
    suspend fun logAction(
        actorUid: String,
        actorRole: String,
        actionType: String,
        targetId: String,
        outcome: String,
        metadata: Map<String, Any> = emptyMap()
    ) {
        try {
            val firestore = FirebaseAdmin.getFirestore()
            val logId = UUID.randomUUID().toString()
            
            val auditLog = mapOf(
                "logId" to logId,
                "actorUid" to actorUid,
                "actorRole" to actorRole,
                "actionType" to actionType,
                "targetId" to targetId,
                "outcome" to outcome,
                "metadata" to metadata,
                "timestamp" to FieldValue.serverTimestamp(),
                "source" to "BACKEND_TRUSTED"  // Marker for server-generated entries
            )
            
            firestore.collection("audit_logs")
                .document(logId)
                .set(auditLog)
                .get()  // Wait for completion
            
            println("[AuditService] Logged: $actionType by $actorRole ($actorUid) -> $outcome")
            
        } catch (e: Exception) {
            // Audit logging failures should not break the main operation
            // but should be logged for investigation
            System.err.println("[AuditService] CRITICAL: Failed to log audit entry: ${e.message}")
            System.err.println("[AuditService] Action: $actionType, Actor: $actorUid, Target: $targetId")
        }
    }
    
    /**
     * Log successful role assignment
     */
    suspend fun logRoleAssignment(
        adminUid: String,
        targetUid: String,
        newRole: String,
        previousRole: String = "STUDENT"
    ) {
        logAction(
            actorUid = adminUid,
            actorRole = "SUPER_ADMIN",
            actionType = "ROLE_ASSIGNED",
            targetId = targetUid,
            outcome = "SUCCESS",
            metadata = mapOf(
                "newRole" to newRole,
                "previousRole" to previousRole
            )
        )
    }
    
    /**
     * Log account suspension
     */
    suspend fun logAccountSuspension(
        adminUid: String,
        targetUid: String,
        reason: String
    ) {
        logAction(
            actorUid = adminUid,
            actorRole = "SUPER_ADMIN",
            actionType = "ACCOUNT_SUSPENDED",
            targetId = targetUid,
            outcome = "SUCCESS",
            metadata = mapOf("reason" to reason)
        )
    }
    
    /**
     * Log medical profile access (Nurse)
     */
    suspend fun logMedicalAccess(
        nurseUid: String,
        studentUid: String,
        accessReason: String
    ) {
        logAction(
            actorUid = nurseUid,
            actorRole = "NURSE",
            actionType = "MEDICAL_PROFILE_ACCESS",
            targetId = studentUid,
            outcome = "SUCCESS",
            metadata = mapOf("reason" to accessReason)
        )
    }
    
    /**
     * Log student lookup (Guard restricted access)
     */
    suspend fun logStudentLookup(
        guardUid: String,
        studentUid: String,
        searchQuery: String
    ) {
        logAction(
            actorUid = guardUid,
            actorRole = "GUARD",
            actionType = "STUDENT_LOOKUP",
            targetId = studentUid,
            outcome = "SUCCESS",
            metadata = mapOf("searchQuery" to searchQuery)
        )
    }
    
    /**
     * Log failed authentication attempt
     */
    suspend fun logFailedAuth(
        uid: String,
        attemptType: String,
        reason: String
    ) {
        logAction(
            actorUid = uid,
            actorRole = "UNKNOWN",
            actionType = "AUTH_FAILED",
            targetId = uid,
            outcome = "FAILURE",
            metadata = mapOf(
                "attemptType" to attemptType,
                "reason" to reason
            )
        )
    }
    
    /**
     * Log PIN reset request
     */
    suspend fun logPinResetRequest(
        staffUid: String,
        staffRole: String,
        requestId: String
    ) {
        logAction(
            actorUid = staffUid,
            actorRole = staffRole,
            actionType = "PIN_RESET_REQUESTED",
            targetId = requestId,
            outcome = "SUCCESS",
            metadata = emptyMap()
        )
    }
    
    /**
     * Log PIN reset approval
     */
    suspend fun logPinResetApproval(
        adminUid: String,
        requestId: String,
        targetStaffUid: String,
        approved: Boolean
    ) {
        logAction(
            actorUid = adminUid,
            actorRole = "SUPER_ADMIN",
            actionType = if (approved) "PIN_RESET_APPROVED" else "PIN_RESET_REJECTED",
            targetId = requestId,
            outcome = "SUCCESS",
            metadata = mapOf("targetStaffUid" to targetStaffUid)
        )
    }
}
