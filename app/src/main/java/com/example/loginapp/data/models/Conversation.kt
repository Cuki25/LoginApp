package com.example.loginapp.data.models

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.ServerTimestamp

/**
 * Emergency conversation model (student-to-staff messaging)
 */
@IgnoreExtraProperties
data class Conversation(
    @PropertyName("conversationId") val conversationId: String = "",
    @PropertyName("conversationType") val conversationType: String = "STUDENT_TO_NURSE",
    
    // Participants
    @PropertyName("studentUid") val studentUid: String = "",
    @PropertyName("studentName") val studentName: String = "",
    @PropertyName("studentNumber") val studentNumber: String = "",
    @PropertyName("stationType") val stationType: String = "NURSE",
    @PropertyName("assignedStaffProfileId") val assignedStaffProfileId: String = "",
    @PropertyName("assignedStaffName") val assignedStaffName: String = "",
    
    // Status
    @PropertyName("status") val status: String = "active",
    @PropertyName("linkedIncidentId") val linkedIncidentId: String = "",
    
    // Metadata
    @PropertyName("lastMessageAt") val lastMessageAt: Timestamp? = null,
    @PropertyName("lastMessageContent") val lastMessageContent: String = "",
    @PropertyName("unreadByStudent") val unreadByStudent: Int = 0,
    @PropertyName("unreadByStaff") val unreadByStaff: Int = 0,
    
    // Timestamps
    @ServerTimestamp
    @PropertyName("createdAt") val createdAt: Timestamp? = null,
    @PropertyName("closedAt") val closedAt: Timestamp? = null,
    
    // Schema versioning
    @PropertyName("schemaVersion") val schemaVersion: Int = 2
) {
    companion object {
        fun fromDocument(doc: DocumentSnapshot): Conversation? {
            return try {
                doc.toObject(Conversation::class.java)?.copy(
                    conversationId = doc.id
                )
            } catch (e: Exception) {
                null
            }
        }
    }
    
    fun isActive(): Boolean = status.lowercase() == "active"
    
    fun hasUnreadMessages(isStudent: Boolean): Boolean {
        return if (isStudent) unreadByStudent > 0 else unreadByStaff > 0
    }
}

/**
 * Message model (subcollection under conversations/{conversationId}/messages/{messageId})
 */
@IgnoreExtraProperties
data class Message(
    @PropertyName("messageId") val messageId: String = "",
    @PropertyName("conversationId") val conversationId: String = "",
    
    // Sender
    @PropertyName("senderId") val senderId: String = "",
    @PropertyName("senderRole") val senderRole: String = "STUDENT",
    @PropertyName("senderName") val senderName: String = "",
    
    // Content
    @PropertyName("content") val content: String = "",
    @PropertyName("floorLocation") val floorLocation: String = "",
    @PropertyName("isBystanderReport") val isBystanderReport: Boolean = false,
    
    // Status
    @ServerTimestamp
    @PropertyName("timestamp") val timestamp: Timestamp? = null,
    @PropertyName("deliveryStatus") val deliveryStatus: String = "sent",
    @PropertyName("readByRecipient") val readByRecipient: Boolean = false,
    @PropertyName("readAt") val readAt: Timestamp? = null,
    
    // Schema versioning
    @PropertyName("schemaVersion") val schemaVersion: Int = 2
) {
    companion object {
        fun fromDocument(doc: DocumentSnapshot): Message? {
            return try {
                doc.toObject(Message::class.java)?.copy(
                    messageId = doc.id
                )
            } catch (e: Exception) {
                null
            }
        }
    }
    
    fun isRead(): Boolean = readByRecipient
    
    fun isSentByStudent(): Boolean = senderRole == "STUDENT"
}

/**
 * Conversation type enum
 */
enum class ConversationType {
    STUDENT_TO_GUARD,
    STUDENT_TO_NURSE,
    BYSTANDER_REPORT,
    INCIDENT_COORDINATION;
    
    companion object {
        fun fromString(value: String?): ConversationType {
            return when (value?.uppercase()?.replace("-", "_")) {
                "STUDENT_TO_GUARD" -> STUDENT_TO_GUARD
                "STUDENT_TO_NURSE" -> STUDENT_TO_NURSE
                "BYSTANDER_REPORT" -> BYSTANDER_REPORT
                "INCIDENT_COORDINATION" -> INCIDENT_COORDINATION
                else -> STUDENT_TO_NURSE
            }
        }
    }
}
