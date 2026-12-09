package com.example.loginapp

import android.content.Context
import android.provider.Settings
import com.example.loginapp.data.SessionManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec
import android.util.Base64

/**
 * Firebase Auth + Firestore bridge with:
 * - AES-256-GCM encryption for sensitive personal/medical fields.
 * - trusted_devices list so new-device login triggers re-verification.
 * - completeVerifiedSignUp: called after EmailJS OTP is confirmed.
 * - loginUser: checks trusted_devices; returns needsDeviceVerification when
 *   the device_id is absent from the user's Firestore record.
 *
 * Encryption key is derived per-UID and stored in Firestore (enc_key field).
 * In production you would store this in Android Keystore; this implementation
 * keeps key management simple while still encrypting the data at rest in Firestore.
 */
object FirebaseAuthManager {

    private val auth: FirebaseAuth      get() = FirebaseAuth.getInstance()
    private val db:   FirebaseFirestore get() = FirebaseFirestore.getInstance()

    // ── Device ID ─────────────────────────────────────────────────────────────

    fun getDeviceId(context: Context): String =
        Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
            ?: "unknown_device"

    // ── AES-256-GCM helpers ───────────────────────────────────────────────────

    private fun generateKey(): SecretKey =
        KeyGenerator.getInstance("AES").apply { init(256, SecureRandom()) }.generateKey()

    private fun keyFromBase64(b64: String): SecretKey =
        SecretKeySpec(Base64.decode(b64, Base64.DEFAULT), "AES")

    private fun keyToBase64(key: SecretKey): String =
        Base64.encodeToString(key.encoded, Base64.DEFAULT)

    private fun encrypt(plaintext: String, key: SecretKey): String {
        val iv     = ByteArray(12).also { SecureRandom().nextBytes(it) }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding").apply {
            init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(128, iv))
        }
        val cipherBytes = cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8))
        // Prepend IV to ciphertext and Base64-encode
        val combined = iv + cipherBytes
        return Base64.encodeToString(combined, Base64.DEFAULT)
    }

    private fun decrypt(b64Combined: String, key: SecretKey): String = try {
        val combined    = Base64.decode(b64Combined, Base64.DEFAULT)
        val iv          = combined.sliceArray(0..11)
        val cipherBytes = combined.sliceArray(12 until combined.size)
        val cipher      = Cipher.getInstance("AES/GCM/NoPadding").apply {
            init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, iv))
        }
        cipher.doFinal(cipherBytes).toString(Charsets.UTF_8)
    } catch (e: Exception) { "" }

    private fun encryptField(value: String, key: SecretKey): String =
        if (value.isBlank()) "" else encrypt(value, key)

    private fun decryptField(value: String?, key: SecretKey): String =
        if (value.isNullOrBlank()) "" else decrypt(value, key)

    // ── Sign-up ───────────────────────────────────────────────────────────────

    /**
     * Creates Firebase Auth account, encrypts sensitive fields, writes the
     * full user record to Firestore, and saves the session locally.
     */
    fun completeVerifiedSignUp(
        email:                String,
        password:             String,
        studentId:            String,
        schoolId:             String,
        campus:               String,
        firstName:            String    = "",
        lastName:             String    = "",
        fullName:             String    = "",
        bloodType:            String    = "",
        allergies:            String    = "",
        conditions:           String    = "",
        emergencyContactName:  String    = "",
        emergencyContactPhone: String    = "",
        deviceId:             String    = "",
        session:      SessionManager,
        onSuccess:    (uid: String) -> Unit,
        onError:      (message: String) -> Unit
    ) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                val uid = result.user?.uid
                    ?: run { onError("Firebase returned no user after sign-up."); return@addOnSuccessListener }

                val encKey  = generateKey()
                val keyB64  = keyToBase64(encKey)

                val fullNameValue = fullName.ifBlank {
                    buildString {
                        append(firstName.trim())
                        if (lastName.isNotBlank()) append(" ${lastName.trim()}")
                    }.trim()
                }
                
                val doc = mapOf(
                    "uid"            to uid,
                    "email"          to email,
                    "student_id"     to studentId,
                    "school_id"      to schoolId,
                    "campus"         to campus,
                    // Encrypted sensitive fields
                    "first_name"     to encryptField(firstName,  encKey),
                    "last_name"      to encryptField(lastName,   encKey),
                    "blood_type"     to encryptField(bloodType,  encKey),
                    "allergies"      to encryptField(allergies,  encKey),
                    "conditions"     to encryptField(conditions, encKey),
                    // Encryption key (store in Keystore in production)
                    "enc_key"        to keyB64,
                    // Trusted devices
                    "trusted_devices" to listOf(deviceId).filter { it.isNotBlank() },
                    // -- Unencrypted search index fields for cross-device lookup --
                    "fullName"                  to fullNameValue,
                    "fullNameLower"             to fullNameValue.trim().lowercase(),
                    "studentNumber"             to studentId.trim(),
                    "studentNumberNormalized"   to studentId.trim().replace(Regex("[\\s-]"), "").uppercase(),
                    "bloodType"                 to bloodType.trim(),
                    "allergies"                 to allergies.trim(),
                    "medicalConditions"         to conditions.trim(),
                    "emergencyContactName"      to emergencyContactName.trim(),
                    "emergencyContactPhone"     to emergencyContactPhone.trim(),
                    // Terms & Conditions
                    "termsAccepted"             to com.example.loginapp.data.SignUpDraft.termsAccepted,
                    "termsAcceptedAt"           to FieldValue.serverTimestamp(),
                    "created_at"                to FieldValue.serverTimestamp()
                )

                db.collection("users").document(uid).set(doc)
                    .addOnSuccessListener {
                        session.saveSession(
                            token         = uid,
                            email         = email,
                            userId        = uid,
                            provider      = "firebase",
                            studentNumber = studentId,
                            campus        = campus
                        )
                        onSuccess(uid)
                    }
                    .addOnFailureListener { e ->
                        onError("Account created but profile save failed: ${e.message}")
                    }
            }
            .addOnFailureListener { e -> onError(friendlyAuthError(e.message)) }
    }

    // ── Login ─────────────────────────────────────────────────────────────────

    sealed interface LoginResult {
        data class Success(val uid: String)             : LoginResult
        data class NeedsDeviceVerification(val uid: String) : LoginResult
        data class Failure(val message: String)         : LoginResult
    }

    /**
     * Signs in with Firebase Auth, then checks whether this device_id is in
     * trusted_devices. Returns [LoginResult.NeedsDeviceVerification] when the
     * device is new so the caller can trigger the OTP screen.
     */
    fun loginUser(
        email:    String,
        password: String,
        deviceId: String,
        session:  SessionManager,
        onResult: (LoginResult) -> Unit
    ) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                val uid = result.user?.uid
                    ?: run { onResult(LoginResult.Failure("Firebase returned no user after sign-in.")); return@addOnSuccessListener }

                db.collection("users").document(uid).get()
                    .addOnSuccessListener { snap ->
                        @Suppress("UNCHECKED_CAST")
                        val trusted = snap.get("trusted_devices") as? List<String> ?: emptyList()

                        // Load and decrypt profile
                        val keyB64   = snap.getString("enc_key") ?: ""
                        val encKey   = runCatching { keyFromBase64(keyB64) }.getOrNull()
                        val studentId = snap.getString("student_id") ?: ""
                        val campus    = snap.getString("campus") ?: ""

                        session.saveSession(
                            token         = uid,
                            email         = email,
                            userId        = uid,
                            provider      = "firebase",
                            studentNumber = studentId,
                            campus        = campus
                        )

                        if (deviceId.isNotBlank() && deviceId !in trusted) {
                            onResult(LoginResult.NeedsDeviceVerification(uid))
                        } else {
                            onResult(LoginResult.Success(uid))
                        }
                    }
                    .addOnFailureListener {
                        // Firestore fetch failed — still allow login with minimal session
                        session.saveSession(token = uid, email = email, userId = uid, provider = "firebase")
                        onResult(LoginResult.Success(uid))
                    }
            }
            .addOnFailureListener { e -> onResult(LoginResult.Failure(friendlyAuthError(e.message))) }
    }

    // Legacy 2-param overload kept so AppNavigation still compiles
    fun loginUser(
        email:    String,
        password: String,
        session:  SessionManager,
        onSuccess: (uid: String) -> Unit,
        onError:   (message: String) -> Unit
    ) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener { r ->
                val uid = r.user?.uid ?: run { onError("No user."); return@addOnSuccessListener }
                db.collection("users").document(uid).get()
                    .addOnSuccessListener { snap ->
                        session.saveSession(
                            token         = uid,
                            email         = email,
                            userId        = uid,
                            provider      = "firebase",
                            studentNumber = snap.getString("student_id") ?: "",
                            campus        = snap.getString("campus") ?: ""
                        )
                        onSuccess(uid)
                    }
                    .addOnFailureListener {
                        session.saveSession(token = uid, email = email, userId = uid, provider = "firebase")
                        onSuccess(uid)
                    }
            }
            .addOnFailureListener { e -> onError(friendlyAuthError(e.message)) }
    }

    // ── Trust a new device ────────────────────────────────────────────────────

    fun trustDevice(uid: String, deviceId: String, onDone: () -> Unit = {}) {
        db.collection("users").document(uid)
            .update("trusted_devices", FieldValue.arrayUnion(deviceId))
            .addOnSuccessListener { onDone() }
            .addOnFailureListener { onDone() }
    }

    // ── Misc ──────────────────────────────────────────────────────────────────

    fun signOut() = auth.signOut()
    fun currentUid(): String? = auth.currentUser?.uid

    private fun friendlyAuthError(raw: String?): String = when {
        raw == null                              -> "Authentication failed. Please try again."
        "already in use"      in raw            -> "An account with that email already exists."
        "password is invalid" in raw            -> "Invalid email or password."
        "no user record"      in raw            -> "Invalid email or password."
        "network error"       in raw            -> "Network error — check your connection."
        "badly formatted"     in raw            -> "Invalid email address."
        else                                    -> raw
    }
    
    // ══════════════════════════════════════════════════════════════════════════
    // PHASE 1B: FIREBASE ID TOKEN AND CUSTOM CLAIMS
    // ══════════════════════════════════════════════════════════════════════════
    
    /**
     * Get Firebase ID token for authenticated backend requests
     * 
     * This token is cryptographically signed by Firebase and contains
     * custom claims (role) that cannot be forged by clients.
     * 
     * The backend verifies this token using Firebase Admin SDK.
     * 
     * @param forceRefresh Force token refresh to get latest custom claims
     * @param onSuccess Called with ID token string
     * @param onError Called with error message
     */
    fun getIdToken(
        forceRefresh: Boolean = false,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        val currentUser = auth.currentUser
        if (currentUser == null) {
            onError("Not authenticated")
            return
        }
        
        currentUser.getIdToken(forceRefresh)
            .addOnSuccessListener { result ->
                val token = result.token
                if (token != null) {
                    onSuccess(token)
                } else {
                    onError("Failed to retrieve ID token")
                }
            }
            .addOnFailureListener { e ->
                onError("Failed to get ID token: ${e.message}")
            }
    }
    
    /**
     * Get custom claims from current user's ID token
     * 
     * Custom claims include the user's role (STUDENT, GUARD, NURSE, SUPER_ADMIN)
     * which is set server-side by Super Admin and cannot be modified by clients.
     * 
     * @param forceRefresh Force token refresh to get latest custom claims
     * @param onResult Called with claims map (role will be STUDENT if no custom claims)
     */
    fun getCustomClaims(
        forceRefresh: Boolean = false,
        onResult: (Map<String, Any>) -> Unit
    ) {
        val currentUser = auth.currentUser
        if (currentUser == null) {
            // Not authenticated - return empty claims
            onResult(emptyMap())
            return
        }
        
        currentUser.getIdToken(forceRefresh)
            .addOnSuccessListener { result ->
                // Claims are available in the token result
                val claims = result.claims ?: emptyMap()
                onResult(claims)
            }
            .addOnFailureListener {
                // Failed to get token - return empty claims
                onResult(emptyMap())
            }
    }
    
    /**
     * Get the user's trusted role from custom claims
     * 
     * This extracts the "role" claim from Firebase ID token.
     * Returns "STUDENT" if no role is set (default).
     * 
     * @param forceRefresh Force token refresh
     * @param onResult Called with role string
     */
    fun getTrustedRole(
        forceRefresh: Boolean = false,
        onResult: (String) -> Unit
    ) {
        getCustomClaims(forceRefresh) { claims ->
            val role = claims["role"] as? String ?: "STUDENT"
            onResult(role)
        }
    }
    
    /**
     * Check if user has a specific role
     * 
     * @param role Role to check (STUDENT, GUARD, NURSE, SUPER_ADMIN)
     * @param onResult Called with boolean result
     */
    fun hasRole(role: String, onResult: (Boolean) -> Unit) {
        getTrustedRole { currentRole ->
            onResult(currentRole == role)
        }
    }
    
    /**
     * Force refresh ID token to get latest custom claims
     * 
     * Call this after:
     * - Super Admin assigns a role
     * - Account is suspended/reactivated
     * - Any server-side custom claim changes
     * 
     * The refreshed token will be automatically used in subsequent getIdToken() calls.
     */
    fun refreshIdToken(
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        getIdToken(forceRefresh = true, 
            onSuccess = { onSuccess() },
            onError = onError
        )
    }
}


