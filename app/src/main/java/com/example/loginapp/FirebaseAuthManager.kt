package com.example.loginapp

import com.example.loginapp.data.SessionManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

/**
 * Thin wrapper around Firebase Authentication and Cloud Firestore.
 *
 * Both functions run entirely on Firebase's own background threads via the
 * Task API, so they are safe to call from any coroutine context or plain
 * Android callback.
 *
 * Firestore document schema under `users/{uid}`:
 * ```
 * {
 *   uid:          String,   // Firebase UID
 *   email:        String,
 *   student_id:   String,   // e.g. "02000123456"
 *   school_id:    String,   // campus identifier, same as `campus` display name
 *   campus:       String,   // "STI College Global City"
 *   created_at:   Timestamp // server timestamp
 * }
 * ```
 */
object FirebaseAuthManager {

    private val auth: FirebaseAuth       get() = FirebaseAuth.getInstance()
    private val db:   FirebaseFirestore  get() = FirebaseFirestore.getInstance()

    // ── Sign-up ───────────────────────────────────────────────────────────────

    /**
     * Called right after the 6-digit OTP is verified.
     *
     * 1. Creates the Firebase Auth account with [email] + [password].
     * 2. Writes the user document to Firestore `users/{uid}`.
     * 3. Saves `uid`, `studentId`, and `campus` into [session] so the app
     *    can work offline.
     *
     * @param email       Verified email address.
     * @param password    Plain-text password (Firebase hashes it).
     * @param studentId   STI student number, e.g. "02000123456".
     * @param schoolId    Same as [campus] — stored as `school_id` in Firestore.
     * @param campus      Human-readable campus name, e.g. "STI College Global City".
     * @param session     [SessionManager] to persist the new session locally.
     * @param onSuccess   Called with the Firebase UID on success.
     * @param onError     Called with a user-friendly message on any failure.
     */
    fun completeVerifiedSignUp(
        email:     String,
        password:  String,
        studentId: String,
        schoolId:  String,
        campus:    String,
        session:   SessionManager,
        onSuccess: (uid: String) -> Unit,
        onError:   (message: String) -> Unit
    ) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { authResult ->
                val uid = authResult.user?.uid
                    ?: run { onError("Firebase returned no user after sign-up."); return@addOnSuccessListener }

                val doc = mapOf(
                    "uid"        to uid,
                    "email"      to email,
                    "student_id" to studentId,
                    "school_id"  to schoolId,
                    "campus"     to campus,
                    "created_at" to FieldValue.serverTimestamp()
                )

                db.collection("users").document(uid)
                    .set(doc)
                    .addOnSuccessListener {
                        // Persist Firebase UID and student metadata locally.
                        session.saveSession(
                            token         = uid,          // use UID as the local token until a custom JWT is issued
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
            .addOnFailureListener { e ->
                onError(friendlyAuthError(e.message))
            }
    }

    // ── Login ─────────────────────────────────────────────────────────────────

    /**
     * Signs the user in with Firebase Authentication and loads their Firestore
     * profile to refresh [session] with the latest `student_id` and `school_id`.
     *
     * @param onSuccess Called with the Firebase UID on success.
     * @param onError   Called with a user-friendly message on any failure.
     */
    fun loginUser(
        email:     String,
        password:  String,
        session:   SessionManager,
        onSuccess: (uid: String) -> Unit,
        onError:   (message: String) -> Unit
    ) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener { authResult ->
                val uid = authResult.user?.uid
                    ?: run { onError("Firebase returned no user after sign-in."); return@addOnSuccessListener }

                db.collection("users").document(uid)
                    .get()
                    .addOnSuccessListener { snap ->
                        val studentId = snap.getString("student_id") ?: ""
                        val schoolId  = snap.getString("school_id")  ?: ""
                        val campus    = snap.getString("campus")      ?: ""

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
                        // Sign-in succeeded — save minimal session even if profile fetch fails.
                        session.saveSession(
                            token    = uid,
                            email    = email,
                            userId   = uid,
                            provider = "firebase"
                        )
                        onSuccess(uid)
                    }
            }
            .addOnFailureListener { e ->
                onError(friendlyAuthError(e.message))
            }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    /** Signs out from Firebase Auth (call on logout). */
    fun signOut() = auth.signOut()

    /** Returns the currently signed-in Firebase user UID, or null if not signed in. */
    fun currentUid(): String? = auth.currentUser?.uid

    /** Translates Firebase error messages into user-friendly strings. */
    private fun friendlyAuthError(raw: String?): String = when {
        raw == null                                   -> "Authentication failed. Please try again."
        "email address is already in use" in raw      -> "An account with that email already exists."
        "password is invalid" in raw                  -> "Invalid email or password."
        "no user record" in raw                       -> "Invalid email or password."
        "network error" in raw                        -> "Network error — check your connection."
        "badly formatted" in raw                      -> "Invalid email address."
        else                                          -> raw
    }
}
