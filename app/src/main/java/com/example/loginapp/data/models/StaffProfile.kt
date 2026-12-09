package com.example.loginapp.data.models

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.ServerTimestamp

/**
 * Staff profile model (Guard/Nurse personnel)
 */
@IgnoreExtraProperties
data class StaffProfile(
    @PropertyName("profileId") val profileId: String = "",
    @PropertyName("stationType") val stationType: String = "GUARD",
    @PropertyName("accountStatus") val accountStatus: String = "active",
    
    // Identity
    @PropertyName("name") val name: String = "",
    @PropertyName("employeeId") val employeeId: String = "",
    @PropertyName("gender") val gender: String = "",
    @PropertyName("dateOfBirth") val dateOfBirth: String = "",
    @PropertyName("phoneNumber") val phoneNumber: String = "",
    
    // Authentication (hashed PIN)
    @PropertyName("pinHash") val pinHash: String = "",
    @PropertyName("pinSalt") val pinSalt: String = "",
    @PropertyName("failedAttempts") val failedAttempts: Int = 0,
    @PropertyName("lockoutCycleCount") val lockoutCycleCount: Int = 0,
    @PropertyName("lockoutUntil") val lockoutUntil: Long = 0L,
    @PropertyName("pinResetRequested") val pinResetRequested: Boolean = false,
    
    // Active session (single-device enforcement)
    @PropertyName("activeDeviceId") val activeDeviceId: String = "",
    @PropertyName("activeSessionToken") val activeSessionToken: String = "",
    @PropertyName("lastActivity") val lastActivity: Timestamp? = null,
    
    // Duty tracking
    @PropertyName("dutyStatus") val dutyStatus: String = "off_duty",
    @PropertyName("dutyStartedAt") val dutyStartedAt: Timestamp? = null,
    @PropertyName("dutyEndedAt") val dutyEndedAt: Timestamp? = null,
    
    // Audit
    @PropertyName("createdBy") val createdBy: String = "",
    @PropertyName("approvedBy") val approvedBy: String = "",
    @ServerTimestamp
    @PropertyName("createdAt") val createdAt: Timestamp? = null,
    @PropertyName("approvedAt") val approvedAt: Timestamp? = null,
    
    // Schema versioning
    @PropertyName("schemaVersion") val schemaVersion: Int = 2
) {
    companion object {
        fun fromDocument(doc: DocumentSnapshot): StaffProfile? {
            return try {
                doc.toObject(StaffProfile::class.java)
            } catch (e: Exception) {
                null
            }
        }
    }
    
    fun isActive(): Boolean = accountStatus.lowercase() == "active"
    
    fun isLocked(): Boolean = lockoutUntil > System.currentTimeMillis()
    
    fun isOnDuty(): Boolean = dutyStatus.lowercase() == "on_duty"
    
    fun hasActiveSession(): Boolean = activeDeviceId.isNotBlank() && activeSessionToken.isNotBlank()
}

/**
 * Staff station type enum
 */
enum class StationType {
    GUARD,
    NURSE;
    
    companion object {
        fun fromString(value: String?): StationType {
            return when (value?.uppercase()) {
                "GUARD" -> GUARD
                "NURSE" -> NURSE
                else -> GUARD
            }
        }
    }
}

/**
 * Duty status enum
 */
enum class DutyStatus {
    ON_DUTY,
    OFF_DUTY,
    TEMPORARILY_UNAVAILABLE,
    RESPONDING;
    
    companion object {
        fun fromString(value: String?): DutyStatus {
            return when (value?.lowercase()?.replace("_", " ")) {
                "on duty", "on_duty" -> ON_DUTY
                "off duty", "off_duty" -> OFF_DUTY
                "temporarily unavailable", "temporarily_unavailable" -> TEMPORARILY_UNAVAILABLE
                "responding" -> RESPONDING
                else -> OFF_DUTY
            }
        }
    }
    
    fun displayName(): String {
        return when (this) {
            ON_DUTY -> "On Duty"
            OFF_DUTY -> "Off Duty"
            TEMPORARILY_UNAVAILABLE -> "Temporarily Unavailable"
            RESPONDING -> "Responding"
        }
    }
}

/**
 * Staff session model (subcollection under staff_profiles/{profileId}/sessions/{sessionToken})
 */
@IgnoreExtraProperties
data class StaffSession(
    @PropertyName("sessionToken") val sessionToken: String = "",
    @PropertyName("deviceId") val deviceId: String = "",
    @PropertyName("deviceLabel") val deviceLabel: String = "",
    @ServerTimestamp
    @PropertyName("createdAt") val createdAt: Timestamp? = null,
    @PropertyName("lastActivity") val lastActivity: Timestamp? = null,
    @PropertyName("status") val status: String = "active",
    @PropertyName("revokedBy") val revokedBy: String = "",
    @PropertyName("revokedAt") val revokedAt: Timestamp? = null
)
