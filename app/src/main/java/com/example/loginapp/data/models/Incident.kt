package com.example.loginapp.data.models

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.ServerTimestamp

/**
 * Emergency incident model - represents SOS alerts and emergency reports
 */
@IgnoreExtraProperties
data class Incident(
    @PropertyName("incidentId") val incidentId: String = "",
    @PropertyName("status") val status: String = IncidentStatus.PENDING.name,
    
    // Reporter information
    @PropertyName("reporterUid") val reporterUid: String = "",
    @PropertyName("reporterType") val reporterType: String = "STUDENT",
    @PropertyName("reporterName") val reporterName: String = "",
    @PropertyName("reporterStudentNumber") val reporterStudentNumber: String = "",
    @PropertyName("isBystanderReport") val isBystanderReport: Boolean = false,
    
    // Incident details
    @PropertyName("incidentCategory") val incidentCategory: String = "MEDICAL_EMERGENCY",
    @PropertyName("campus") val campus: String = "",
    @PropertyName("reportedFloor") val reportedFloor: String = "",
    @PropertyName("roomNumber") val roomNumber: String = "",
    @PropertyName("locationDescription") val locationDescription: String = "",
    @PropertyName("additionalNotes") val additionalNotes: String = "",
    
    // Assignment
    @PropertyName("assignedStation") val assignedStation: String = "", // GUARD or NURSE
    @PropertyName("assignedStaffProfileId") val assignedStaffProfileId: String = "",
    @PropertyName("assignedStaffName") val assignedStaffName: String = "",
    
    // Linked resources
    @PropertyName("conversationId") val conversationId: String = "",
    
    // Lifecycle timestamps (server-managed)
    @ServerTimestamp
    @PropertyName("createdAt") val createdAt: Timestamp? = null,
    @PropertyName("acknowledgedAt") val acknowledgedAt: Timestamp? = null,
    @PropertyName("assignedAt") val assignedAt: Timestamp? = null,
    @PropertyName("respondingAt") val respondingAt: Timestamp? = null,
    @PropertyName("arrivedAt") val arrivedAt: Timestamp? = null,
    @PropertyName("resolvedAt") val resolvedAt: Timestamp? = null,
    
    // Resolution
    @PropertyName("resolutionCategory") val resolutionCategory: String = "",
    @PropertyName("resolutionNotes") val resolutionNotes: String = "",
    @PropertyName("referredToHospital") val referredToHospital: Boolean = false,
    @PropertyName("hospitalName") val hospitalName: String = "",
    
    // Escalation
    @PropertyName("escalatedAt") val escalatedAt: Timestamp? = null,
    @PropertyName("escalatedTo") val escalatedTo: String = "",
    @PropertyName("escalationReason") val escalationReason: String = "",
    
    // Archive
    @PropertyName("archived") val archived: Boolean = false,
    @PropertyName("archivedAt") val archivedAt: Timestamp? = null,
    
    // Schema versioning
    @PropertyName("schemaVersion") val schemaVersion: Int = 2
) {
    companion object {
        fun fromDocument(doc: DocumentSnapshot): Incident? {
            return try {
                doc.toObject(Incident::class.java)?.copy(
                    incidentId = doc.id
                )
            } catch (e: Exception) {
                null
            }
        }
        
        /**
         * Generate incident ID in format: INC-YYYYMMDD-NNN
         */
        fun generateIncidentId(sequenceNumber: Int): String {
            val date = java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.US)
                .format(java.util.Date())
            return "INC-$date-${sequenceNumber.toString().padStart(3, '0')}"
        }
    }
    
    fun getStatusEnum(): IncidentStatus = IncidentStatus.fromString(status)
    
    fun isActive(): Boolean = getStatusEnum() !in setOf(IncidentStatus.RESOLVED, IncidentStatus.CANCELLED)
    
    fun isAssigned(): Boolean = assignedStaffProfileId.isNotBlank()
    
    /**
     * Calculate response time in minutes (from creation to acknowledgment)
     */
    fun getAcknowledgmentTimeMinutes(): Long? {
        val created = createdAt?.toDate()?.time ?: return null
        val acked = acknowledgedAt?.toDate()?.time ?: return null
        return (acked - created) / 60000
    }
    
    /**
     * Calculate time to arrival in minutes (from creation to on-scene)
     */
    fun getArrivalTimeMinutes(): Long? {
        val created = createdAt?.toDate()?.time ?: return null
        val arrived = arrivedAt?.toDate()?.time ?: return null
        return (arrived - created) / 60000
    }
    
    /**
     * Calculate total resolution time in minutes
     */
    fun getResolutionTimeMinutes(): Long? {
        val created = createdAt?.toDate()?.time ?: return null
        val resolved = resolvedAt?.toDate()?.time ?: return null
        return (resolved - created) / 60000
    }
}

/**
 * Incident event - timeline entry for status changes and actions
 */
@IgnoreExtraProperties
data class IncidentEvent(
    @PropertyName("eventId") val eventId: String = "",
    @PropertyName("eventType") val eventType: String = "", // STATUS_CHANGE, NOTE_ADDED, ESCALATION, etc.
    @PropertyName("fromStatus") val fromStatus: String = "",
    @PropertyName("toStatus") val toStatus: String = "",
    @PropertyName("performedBy") val performedBy: String = "", // profileId or uid
    @PropertyName("performedByName") val performedByName: String = "",
    @PropertyName("performedByRole") val performedByRole: String = "", // STUDENT, GUARD, NURSE, SUPER_ADMIN
    @ServerTimestamp
    @PropertyName("timestamp") val timestamp: Timestamp? = null,
    @PropertyName("notes") val notes: String = "",
    @PropertyName("metadata") val metadata: Map<String, Any> = emptyMap()
)

/**
 * Incident category enum
 */
enum class IncidentCategory(val displayNameEn: String, val displayNameTl: String) {
    MEDICAL_EMERGENCY("Medical Emergency", "Medikal na Emerhensya"),
    INJURY("Injury", "Pinsala"),
    ILLNESS("Illness", "Karamdaman"),
    CARDIAC("Cardiac Event", "Cardiac Event"),
    RESPIRATORY("Breathing Problem", "Problema sa Paghinga"),
    ALLERGIC_REACTION("Allergic Reaction", "Reaksyon sa Allergy"),
    SEIZURE("Seizure", "Seizure"),
    UNCONSCIOUS("Unconscious Person", "Walang Malay"),
    BLEEDING("Severe Bleeding", "Malubhang Pagdurugo"),
    FALL("Fall/Trauma", "Pagkahulog/Trauma"),
    OTHER("Other Emergency", "Iba Pang Emerhensya");
    
    companion object {
        fun fromString(value: String?): IncidentCategory {
            return values().find { it.name == value?.uppercase() } ?: OTHER
        }
    }
}
