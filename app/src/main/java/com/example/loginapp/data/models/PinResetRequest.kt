package com.example.loginapp.data.models

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.ServerTimestamp

/**
 * PIN reset request model
 */
@IgnoreExtraProperties
data class PinResetRequest(
    @PropertyName("requestId") val requestId: String = "",
    @PropertyName("profileId") val profileId: String = "",
    @PropertyName("employeeId") val employeeId: String = "",
    @PropertyName("staffName") val staffName: String = "",
    @PropertyName("stationType") val stationType: String = "GUARD",
    @PropertyName("requestStatus") val requestStatus: String = "pending",
    @ServerTimestamp
    @PropertyName("requestedAt") val requestedAt: Timestamp? = null,
    @PropertyName("approvedBy") val approvedBy: String = "",
    @PropertyName("approvedByName") val approvedByName: String = "",
    @PropertyName("approvedAt") val approvedAt: Timestamp? = null,
    @PropertyName("rejectedReason") val rejectedReason: String = "",
    @PropertyName("notes") val notes: String = ""
) {
    companion object {
        fun fromDocument(doc: DocumentSnapshot): PinResetRequest? {
            return try {
                doc.toObject(PinResetRequest::class.java)?.copy(
                    requestId = doc.id
                )
            } catch (e: Exception) {
                null
            }
        }
    }
    
    fun isPending(): Boolean = requestStatus.lowercase() == "pending"
    fun isApproved(): Boolean = requestStatus.lowercase() == "approved"
    fun isRejected(): Boolean = requestStatus.lowercase() == "rejected"
}

/**
 * PIN reset request status enum
 */
enum class PinResetStatus {
    PENDING,
    APPROVED,
    REJECTED,
    COMPLETED;
    
    companion object {
        fun fromString(value: String?): PinResetStatus {
            return when (value?.uppercase()) {
                "PENDING" -> PENDING
                "APPROVED" -> APPROVED
                "REJECTED" -> REJECTED
                "COMPLETED" -> COMPLETED
                else -> PENDING
            }
        }
    }
}
