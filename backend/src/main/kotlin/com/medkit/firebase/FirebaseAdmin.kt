package com.medkit.firebase

import com.google.auth.oauth2.GoogleCredentials
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserRecord
import com.google.firebase.cloud.FirestoreClient
import com.google.cloud.firestore.Firestore
import com.medkit.config.AppConfig
import java.io.FileInputStream
import java.io.File

/**
 * Firebase Admin SDK initialization and service access
 * 
 * This provides server-side Firebase operations including:
 * - Custom claims management (trusted role assignment)
 * - User account management
 * - Firestore server operations
 */
object FirebaseAdmin {
    
    private var initialized = false
    private lateinit var app: FirebaseApp
    
    /**
     * Initialize Firebase Admin SDK
     * 
     * Requires FIREBASE_SERVICE_ACCOUNT_KEY environment variable
     * pointing to the service account JSON file path
     */
    fun init() {
        if (initialized) {
            println("[FirebaseAdmin] Already initialized")
            return
        }
        
        try {
            val serviceAccountPath = System.getenv("FIREBASE_SERVICE_ACCOUNT_KEY")
                ?: AppConfig.firebaseServiceAccountPath
                ?: throw IllegalStateException(
                    "FIREBASE_SERVICE_ACCOUNT_KEY environment variable not set. " +
                    "Please provide the path to your Firebase service account JSON file."
                )
            
            val serviceAccountFile = File(serviceAccountPath)
            if (!serviceAccountFile.exists()) {
                throw IllegalStateException(
                    "Firebase service account file not found at: $serviceAccountPath"
                )
            }
            
            println("[FirebaseAdmin] Initializing with service account: $serviceAccountPath")
            
            val serviceAccount = FileInputStream(serviceAccountFile)
            val credentials = GoogleCredentials.fromStream(serviceAccount)
            
            val options = FirebaseOptions.builder()
                .setCredentials(credentials)
                .build()
            
            app = FirebaseApp.initializeApp(options)
            initialized = true
            
            println("[FirebaseAdmin] Successfully initialized")
        } catch (e: Exception) {
            println("[FirebaseAdmin] CRITICAL: Failed to initialize Firebase Admin SDK")
            println("[FirebaseAdmin] Error: ${e.message}")
            throw e
        }
    }
    
    /**
     * Get Firebase Auth instance for user management
     */
    fun getAuth(): FirebaseAuth {
        checkInitialized()
        return FirebaseAuth.getInstance(app)
    }
    
    /**
     * Get Firestore instance for server-side database operations
     */
    fun getFirestore(): Firestore {
        checkInitialized()
        return FirestoreClient.getFirestore(app)
    }
    
    /**
     * Set custom claims for a user
     * 
     * Custom claims are cryptographically signed by Firebase and cannot be
     * forged by clients. This is the trusted mechanism for role assignment.
     * 
     * @param uid Firebase Auth UID
     * @param claims Map of claim key-value pairs (e.g., mapOf("role" to "GUARD"))
     */
    suspend fun setCustomClaims(uid: String, claims: Map<String, Any>) {
        try {
            val auth = getAuth()
            auth.setCustomUserClaims(uid, claims)
            println("[FirebaseAdmin] Set custom claims for user $uid: $claims")
        } catch (e: Exception) {
            println("[FirebaseAdmin] Failed to set custom claims for $uid: ${e.message}")
            throw e
        }
    }
    
    /**
     * Get user record by UID
     */
    suspend fun getUserByUid(uid: String): UserRecord {
        try {
            val auth = getAuth()
            return auth.getUser(uid)
        } catch (e: Exception) {
            println("[FirebaseAdmin] Failed to get user $uid: ${e.message}")
            throw e
        }
    }
    
    /**
     * Get user record by email
     */
    suspend fun getUserByEmail(email: String): UserRecord {
        try {
            val auth = getAuth()
            return auth.getUserByEmail(email)
        } catch (e: Exception) {
            println("[FirebaseAdmin] Failed to get user by email $email: ${e.message}")
            throw e
        }
    }
    
    /**
     * Verify ID token and return decoded token with claims
     */
    suspend fun verifyIdToken(idToken: String): Map<String, Any> {
        try {
            val auth = getAuth()
            val decodedToken = auth.verifyIdToken(idToken)
            return decodedToken.claims
        } catch (e: Exception) {
            println("[FirebaseAdmin] Failed to verify ID token: ${e.message}")
            throw e
        }
    }
    
    /**
     * Create new user account
     */
    suspend fun createUser(email: String, password: String, displayName: String? = null): UserRecord {
        try {
            val auth = getAuth()
            val request = UserRecord.CreateRequest()
                .setEmail(email)
                .setPassword(password)
                .setEmailVerified(false)
            
            if (displayName != null) {
                request.setDisplayName(displayName)
            }
            
            val userRecord = auth.createUser(request)
            println("[FirebaseAdmin] Created user: ${userRecord.uid} ($email)")
            return userRecord
        } catch (e: Exception) {
            println("[FirebaseAdmin] Failed to create user $email: ${e.message}")
            throw e
        }
    }
    
    /**
     * Update user account
     */
    suspend fun updateUser(uid: String, updates: Map<String, Any>): UserRecord {
        try {
            val auth = getAuth()
            val request = UserRecord.UpdateRequest(uid)
            
            updates["email"]?.let { request.setEmail(it as String) }
            updates["password"]?.let { request.setPassword(it as String) }
            updates["displayName"]?.let { request.setDisplayName(it as String) }
            updates["disabled"]?.let { request.setDisabled(it as Boolean) }
            
            val userRecord = auth.updateUser(request)
            println("[FirebaseAdmin] Updated user: ${userRecord.uid}")
            return userRecord
        } catch (e: Exception) {
            println("[FirebaseAdmin] Failed to update user $uid: ${e.message}")
            throw e
        }
    }
    
    /**
     * Delete user account
     */
    suspend fun deleteUser(uid: String) {
        try {
            val auth = getAuth()
            auth.deleteUser(uid)
            println("[FirebaseAdmin] Deleted user: $uid")
        } catch (e: Exception) {
            println("[FirebaseAdmin] Failed to delete user $uid: ${e.message}")
            throw e
        }
    }
    
    /**
     * Disable user account
     */
    suspend fun disableUser(uid: String) {
        try {
            val auth = getAuth()
            val request = UserRecord.UpdateRequest(uid).setDisabled(true)
            auth.updateUser(request)
            println("[FirebaseAdmin] Disabled user: $uid")
        } catch (e: Exception) {
            println("[FirebaseAdmin] Failed to disable user $uid: ${e.message}")
            throw e
        }
    }
    
    /**
     * Enable user account
     */
    suspend fun enableUser(uid: String) {
        try {
            val auth = getAuth()
            val request = UserRecord.UpdateRequest(uid).setDisabled(false)
            auth.updateUser(request)
            println("[FirebaseAdmin] Enabled user: $uid")
        } catch (e: Exception) {
            println("[FirebaseAdmin] Failed to enable user $uid: ${e.message}")
            throw e
        }
    }
    
    private fun checkInitialized() {
        if (!initialized) {
            throw IllegalStateException(
                "FirebaseAdmin not initialized. Call FirebaseAdmin.init() first."
            )
        }
    }
}
