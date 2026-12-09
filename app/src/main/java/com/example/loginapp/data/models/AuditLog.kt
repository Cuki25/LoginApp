package com.example.loginapp.data.models

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.ServerTimestamp

/**
 * Audit log model for tracking sensitive operations
 */
@IgnoreExtraProperties
data class AuditLog(
    @PropertyName("logId") val logId: String = "",
    @PropertyName("eventType") val eventType: String = "",
    
    // Actor (who performed the action)
    @PropertyName("actorUid") val actorUid: String = "",
    @PropertyName("actorRole") val actorRole: String = "",
    @PropertyName("actorName") val actorName: String = "",
    @PropertyName("actorStationId") val actorStationId: String = "",
    
    // Target (what was acted upon)
    @PropertyName("targetResourceType") val targetResourceType: String = "",
    @PropertyName("targetResourceId") val targetResourceId: String = "",
    @PropertyName("targetName") val targetName: String = "",
    
    // Action
    @PropertyName("action") val action: String = "",
    @PropertyName("outcome") val outcome: String = "success",
    @PropertyName("failureReason") val failureReason: String = "",
    
    // Context
    @PropertyName("ipAddress") val ipAddress: String = "",
    @PropertyName("deviceId") val deviceId: String = "",
    @ServerTimestamp
    @PropertyName("timestamp") val timestamp: Timestamp? = null,
    @PropertyName("metadata") val metadata: Map<String, Any> = emptyMap()
) {
    companion object {
        fun fromDocument(doc: DocumentSnapshot): AuditLog? {
            return try {
                doc.toObject(AuditLog::class.java)?.copy(
                    logId = doc.id
                )
            } catch (e: Exception) {
                null
            }
        }
    }
}

/**
 * Audit event types
 */
enum class AuditEventType(val displayName: String) {
    // Authentication
    STAFF_PIN_ATTEMPT("Staff PIN Attempt"),
    STAFF_PIN_SUCCESS("Staff PIN Success"),
    STAFF_PIN_LOCKOUT("Staff PIN Lockout"),
    STAFF_SESSION_CLAIMED("Staff Session Claimed"),
    STAFF_SESSION_REVOKED("Staff Session Revoked"),
    
    // Personnel Management
    STAFF_PROFILE_CREATED("Staff Profile Created"),
    STAFF_PROFILE_APPROVED("Staff Profile Approved"),
    STAFF_PROFILE_SUSPENDED("Staff Profile Suspended"),
    STAFF_PROFILE_REACTIVATED("Staff Profile Reactivated"),
    STAFF_PIN_RESET("Staff PIN Reset"),
    
    // Student Management
    STUDENT_ACCOUNT_SUSPENDED("Student Account Suspended"),
    STUDENT_ACCOUNT_REACTIVATED("Student Account Reactivated"),
    STUDENT_LOOKUP_MEDICAL("Student Medical Lookup"),
    STUDENT_LOOKUP_GENERAL("Student General Lookup"),
    
    // Incident Management
    INCIDENT_CREATED("Incident Created"),
    INCIDENT_ACKNOWLEDGED("Incident Acknowledged"),
    INCIDENT_ASSIGNED("Incident Assigned"),
    INCIDENT_REASSIGNED("Incident Reassigned"),
    INCIDENT_STATUS_CHANGED("Incident Status Changed"),
    INCIDENT_RESOLVED("Incident Resolved"),
    INCIDENT_ESCALATED("Incident Escalated"),
    
    // Configuration
    CLINIC_STATUS_CHANGED("Clinic Status Changed"),
    CAMPUS_CONFIG_UPDATED("Campus Config Updated"),
    EMERGENCY_DIRECTORY_UPDATED("Emergency Directory Updated"),
    
    // Administrative
    PIN_RESET_REQUEST_APPROVED("PIN Reset Request Approved"),
    PIN_RESET_REQUEST_REJECTED("PIN Reset Request Rejected"),
    DEVICE_SESSION_REVOKED("Device Session Revoked"),
    DUTY_STATUS_CHANGED("Duty Status Changed"),
    
    // Data Access
    SENSITIVE_RECORD_ACCESSED("Sensitive Record Accessed"),
    REPORT_GENERATED("Report Generated");
    
    companion object {
        fun fromString(value: String?): AuditEventType {
            return values().find { it.name == value?.uppercase() } ?: SENSITIVE_RECORD_ACCESSED
        }
    }
}
