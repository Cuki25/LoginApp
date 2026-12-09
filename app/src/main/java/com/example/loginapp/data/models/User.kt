package com.example.loginapp.data.models

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.ServerTimestamp

/**
 * Student user account model
 */
@IgnoreExtraProperties
data class User(
    @PropertyName("uid") val uid: String = "",
    @PropertyName("email") val email: String = "",
    @PropertyName("role") val role: String = "STUDENT",
    @PropertyName("accountStatus") val accountStatus: String = "active",
    
    // Identity (search index - unencrypted)
    @PropertyName("studentNumber") val studentNumber: String = "",
    @PropertyName("campus") val campus: String = "",
    @PropertyName("fullName") val fullName: String = "",
    @PropertyName("fullNameLower") val fullNameLower: String = "",
    @PropertyName("studentNumberNormalized") val studentNumberNormalized: String = "",
    
    // Academic information
    @PropertyName("academicLevel") val academicLevel: String = "", // COLLEGE, SHS
    @PropertyName("course") val course: String = "",
    @PropertyName("strand") val strand: String = "",
    @PropertyName("section") val section: String = "",
    @PropertyName("yearLevel") val yearLevel: Int = 0,
    
    // Encrypted sensitive fields (AES-256-GCM)
    @PropertyName("first_name_enc") val firstNameEnc: String = "",
    @PropertyName("last_name_enc") val lastNameEnc: String = "",
    @PropertyName("dateOfBirth_enc") val dateOfBirthEnc: String = "",
    @PropertyName("phoneNumber_enc") val phoneNumberEnc: String = "",
    
    // Medical (search index + encrypted detail)
    @PropertyName("bloodType") val bloodType: String = "",
    @PropertyName("allergies") val allergies: String = "",
    @PropertyName("medicalConditions") val medicalConditions: String = "",
    @PropertyName("bloodType_enc") val bloodTypeEnc: String = "",
    @PropertyName("allergies_enc") val allergiesEnc: String = "",
    @PropertyName("conditions_enc") val conditionsEnc: String = "",
    @PropertyName("medications_enc") val medicationsEnc: String = "",
    
    // Emergency contacts (unencrypted for emergency access)
    @PropertyName("emergencyContactName") val emergencyContactName: String = "",
    @PropertyName("emergencyContactPhone") val emergencyContactPhone: String = "",
    @PropertyName("emergencyContactRelation") val emergencyContactRelation: String = "",
    @PropertyName("emergencyContact2Name") val emergencyContact2Name: String = "",
    @PropertyName("emergencyContact2Phone") val emergencyContact2Phone: String = "",
    @PropertyName("emergencyContact2Relation") val emergencyContact2Relation: String = "",
    
    // Security
    @PropertyName("enc_key") val encKey: String = "",
    @PropertyName("trusted_devices") val trustedDevices: List<String> = emptyList(),
    
    // Consent
    @PropertyName("termsAccepted") val termsAccepted: Boolean = false,
    @PropertyName("termsAcceptedAt") val termsAcceptedAt: Timestamp? = null,
    
    // Timestamps
    @ServerTimestamp
    @PropertyName("createdAt") val createdAt: Timestamp? = null,
    @PropertyName("updatedAt") val updatedAt: Timestamp? = null,
    
    // Schema versioning
    @PropertyName("schemaVersion") val schemaVersion: Int = 2
) {
    companion object {
        fun fromDocument(doc: DocumentSnapshot): User? {
            return try {
                doc.toObject(User::class.java)
            } catch (e: Exception) {
                null
            }
        }
    }
    
    fun isActive(): Boolean = accountStatus.lowercase() == "active"
    
    fun isSuspended(): Boolean = accountStatus.lowercase() == "suspended"
    
    fun hasEmergencyContact(): Boolean = emergencyContactName.isNotBlank() && emergencyContactPhone.isNotBlank()
    
    fun hasMedicalInfo(): Boolean = bloodType.isNotBlank() || allergies.isNotBlank() || medicalConditions.isNotBlank()
}

/**
 * User role enum
 */
enum class UserRole {
    STUDENT,
    GUARD,
    NURSE,
    SUPER_ADMIN;
    
    companion object {
        fun fromString(value: String?): UserRole {
            return when (value?.uppercase()) {
                "STUDENT" -> STUDENT
                "GUARD" -> GUARD
                "NURSE" -> NURSE
                "SUPER_ADMIN" -> SUPER_ADMIN
                else -> STUDENT
            }
        }
    }
}

/**
 * Account status enum
 */
enum class AccountStatus {
    ACTIVE,
    SUSPENDED,
    PENDING_VERIFICATION,
    DELETED;
    
    companion object {
        fun fromString(value: String?): AccountStatus {
            return when (value?.lowercase()) {
                "active" -> ACTIVE
                "suspended" -> SUSPENDED
                "pending_verification" -> PENDING_VERIFICATION
                "deleted" -> DELETED
                else -> ACTIVE
            }
        }
    }
}
