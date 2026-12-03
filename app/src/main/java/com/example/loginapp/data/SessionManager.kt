package com.example.loginapp.data

import android.content.Context

/**
 * Persists the authenticated session across app restarts using SharedPreferences.
 *
 * Keys stored:
 *  - is_logged_in    Boolean
 *  - jwt_token       String  — Ktor Bearer token
 *  - user_email      String
 *  - user_id         String  — Ktor UUID (also used as Firebase UID fallback)
 *  - auth_provider   String  — "local" | "google" | "microsoft" | "firebase"
 *  - user_role       String  — "user" | "admin" | "super_admin"
 *  - student_number  String  — 02000XXXXXX
 *  - campus          String  — e.g. "STI College Global City"
 */
class SessionManager(context: Context) {

    private val prefs =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    // ── Write ─────────────────────────────────────────────────────────────────

    fun saveSession(
        token:         String,
        email:         String,
        userId:        String,
        provider:      String = "local",
        role:          String = "user",
        studentNumber: String = "",
        campus:        String = "STI College Global City"
    ) {
        prefs.edit()
            .putBoolean(KEY_IS_LOGGED_IN, true)
            .putString(KEY_TOKEN,          token)
            .putString(KEY_EMAIL,          email)
            .putString(KEY_USER_ID,        userId)
            .putString(KEY_PROVIDER,       provider)
            .putString(KEY_ROLE,           role)
            .putString(KEY_STUDENT_NUMBER, studentNumber)
            .putString(KEY_CAMPUS,         campus)
            .apply()
    }

    fun clearSession() {
        prefs.edit().clear().apply()
    }

    // ── Read ──────────────────────────────────────────────────────────────────

    fun isLoggedIn():     Boolean = prefs.getBoolean(KEY_IS_LOGGED_IN, false)
    fun getToken():       String? = prefs.getString(KEY_TOKEN,          null)
    fun getEmail():       String? = prefs.getString(KEY_EMAIL,          null)
    fun getUserId():      String? = prefs.getString(KEY_USER_ID,        null)
    fun getProvider():    String? = prefs.getString(KEY_PROVIDER,       null)
    fun getRole():        String  = prefs.getString(KEY_ROLE,           null) ?: "user"
    fun getStudentNumber(): String = prefs.getString(KEY_STUDENT_NUMBER, null) ?: ""
    fun getCampus():      String  = prefs.getString(KEY_CAMPUS,         null) ?: ""

    fun getBearerHeader(): String? = getToken()?.let { "Bearer $it" }

    companion object {
        private const val PREFS_NAME          = "medkit_session"
        private const val KEY_IS_LOGGED_IN    = "is_logged_in"
        private const val KEY_TOKEN           = "jwt_token"
        private const val KEY_EMAIL           = "user_email"
        private const val KEY_USER_ID         = "user_id"
        private const val KEY_PROVIDER        = "auth_provider"
        private const val KEY_ROLE            = "user_role"
        private const val KEY_STUDENT_NUMBER  = "student_number"
        private const val KEY_CAMPUS          = "campus"
    }
}
