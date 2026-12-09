package com.example.loginapp.data.models

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.ServerTimestamp

/**
 * Clinic availability status model
 */
@IgnoreExtraProperties
data class ClinicStatus(
    @PropertyName("statusId") val statusId: String = "current",
    @PropertyName("status") val status: String = "AVAILABLE",
    @PropertyName("statusMessage") val statusMessage: String = "",
    @PropertyName("lastUpdatedBy") val lastUpdatedBy: String = "",
    @PropertyName("lastUpdatedByName") val lastUpdatedByName: String = "",
    @ServerTimestamp
    @PropertyName("updatedAt") val updatedAt: Timestamp? = null
) {
    companion object {
        fun fromDocument(doc: DocumentSnapshot): ClinicStatus? {
            return try {
                doc.toObject(ClinicStatus::class.java)
            } catch (e: Exception) {
                null
            }
        }
    }
    
    fun isAvailable(): Boolean = status.uppercase() == "AVAILABLE"
}

/**
 * Clinic status enum
 */
enum class ClinicAvailability {
    AVAILABLE,
    TEMPORARILY_UNAVAILABLE,
    BUSY,
    CLOSED;
    
    companion object {
        fun fromString(value: String?): ClinicAvailability {
            return when (value?.uppercase()?.replace("_", " ")) {
                "AVAILABLE" -> AVAILABLE
                "TEMPORARILY UNAVAILABLE", "TEMPORARILY_UNAVAILABLE" -> TEMPORARILY_UNAVAILABLE
                "BUSY" -> BUSY
                "CLOSED" -> CLOSED
                else -> AVAILABLE
            }
        }
    }
    
    fun displayName(): String {
        return when (this) {
            AVAILABLE -> "Available"
            TEMPORARILY_UNAVAILABLE -> "Temporarily Unavailable"
            BUSY -> "Busy"
            CLOSED -> "Closed"
        }
    }
    
    fun displayNameTagalog(): String {
        return when (this) {
            AVAILABLE -> "Bukas"
            TEMPORARILY_UNAVAILABLE -> "Pansamantalang Hindi Available"
            BUSY -> "Abala"
            CLOSED -> "Sarado"
        }
    }
}
