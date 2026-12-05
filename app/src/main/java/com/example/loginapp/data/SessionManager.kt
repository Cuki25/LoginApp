package com.example.loginapp.data

import android.content.Context

/**
 * Persists the authenticated session and user preferences in SharedPreferences.
 *
 * Keys: is_logged_in, jwt_token, user_email, user_id, auth_provider, user_role,
 *       student_number, campus,
 *       sos_setup_completed, ec_name, ec_phone, blood_type
 */
class SessionManager(context: Context) {

    private val prefs =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    // ── Auth session ──────────────────────────────────────────────────────────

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

    fun clearSession() { prefs.edit().clear().apply() }

    fun isLoggedIn():       Boolean = prefs.getBoolean(KEY_IS_LOGGED_IN, false)
    fun getToken():         String? = prefs.getString(KEY_TOKEN,          null)
    fun getEmail():         String? = prefs.getString(KEY_EMAIL,          null)
    fun getUserId():        String? = prefs.getString(KEY_USER_ID,        null)
    fun getProvider():      String? = prefs.getString(KEY_PROVIDER,       null)
    fun getRole():          String  = prefs.getString(KEY_ROLE,           null) ?: "user"
    fun getStudentNumber(): String  = prefs.getString(KEY_STUDENT_NUMBER, null) ?: ""
    fun getCampus():        String  = prefs.getString(KEY_CAMPUS,         null) ?: ""

    fun getBearerHeader(): String? = getToken()?.let { "Bearer $it" }

    // ── SOS setup ─────────────────────────────────────────────────────────────

    fun isSosSetUp(): Boolean = prefs.getBoolean(KEY_SOS_SETUP, false)

    fun setSosSetUp(completed: Boolean) {
        prefs.edit().putBoolean(KEY_SOS_SETUP, completed).apply()
    }

    // ── Emergency contact & medical quick-fields ──────────────────────────────

    fun getEcName():    String = prefs.getString(KEY_EC_NAME,    null) ?: ""
    fun getEcPhone():   String = prefs.getString(KEY_EC_PHONE,   null) ?: ""
    fun getBloodType(): String = prefs.getString(KEY_BLOOD_TYPE, null) ?: ""
    fun getFullName():  String = prefs.getString(KEY_FULL_NAME,  null) ?: ""
    fun getAllergies():  String = prefs.getString(KEY_ALLERGIES,  null) ?: ""
    fun getConditions(): String = prefs.getString(KEY_CONDITIONS, null) ?: ""

    fun saveSosProfile(
        ecName:    String,
        ecPhone:   String,
        bloodType: String,
        fullName:  String  = getFullName(),
        allergies: String  = getAllergies(),
        conditions: String = getConditions()
    ) {
        prefs.edit()
            .putString(KEY_EC_NAME,    ecName)
            .putString(KEY_EC_PHONE,   ecPhone)
            .putString(KEY_BLOOD_TYPE, bloodType)
            .putString(KEY_FULL_NAME,  fullName)
            .putString(KEY_ALLERGIES,  allergies)
            .putString(KEY_CONDITIONS, conditions)
            .apply()
    }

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
        // SOS
        private const val KEY_SOS_SETUP       = "sos_setup_completed"
        private const val KEY_EC_NAME         = "emergency_contact_name"
        private const val KEY_EC_PHONE        = "emergency_contact_phone"
        private const val KEY_BLOOD_TYPE      = "blood_type"
        private const val KEY_FULL_NAME       = "full_name"
        private const val KEY_ALLERGIES       = "allergies"
        private const val KEY_CONDITIONS      = "conditions"
    }
}
