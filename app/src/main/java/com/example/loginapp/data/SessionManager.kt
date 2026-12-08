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
        token:          String,
        email:          String,
        userId:         String,
        provider:       String = "local",
        role:           String = "user",
        studentNumber:  String = "",
        campus:         String = "STI College Global City",
        academicLevel:  String = "",
        courseOrStrand: String = "",
        sectionNumber:  String = "",
        religion:       String = "",
        dateOfBirth:    String = ""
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
            .putString(KEY_ACADEMIC_LEVEL, academicLevel)
            .putString(KEY_COURSE_STRAND,  courseOrStrand)
            .putString(KEY_SECTION_NUMBER, sectionNumber)
            .putString(KEY_RELIGION,       religion)
            .putString(KEY_DATE_OF_BIRTH,  dateOfBirth)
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
    fun getAcademicLevel(): String  = prefs.getString(KEY_ACADEMIC_LEVEL, null) ?: ""
    fun getCourseOrStrand(): String = prefs.getString(KEY_COURSE_STRAND,  null) ?: ""
    fun getSectionNumber(): String  = prefs.getString(KEY_SECTION_NUMBER, null) ?: ""
    fun getReligion():      String  = prefs.getString(KEY_RELIGION,       null) ?: ""
    fun getDateOfBirth():   String  = prefs.getString(KEY_DATE_OF_BIRTH,  null) ?: ""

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

    // ── Station Staff Profile (Guard / Nurse multi-device management) ─────────

    fun getActiveStaffProfileId(): String = prefs.getString(KEY_ACTIVE_STAFF_PROFILE_ID, null) ?: ""
    fun getActiveStaffName(): String = prefs.getString(KEY_ACTIVE_STAFF_NAME, null) ?: ""
    fun getActiveStaffSessionToken(): String = prefs.getString(KEY_ACTIVE_STAFF_SESSION_TOKEN, null) ?: ""
    fun getActiveStaffEmployeeId(): String = prefs.getString(KEY_ACTIVE_STAFF_EMPLOYEE_ID, null) ?: ""
    fun getActiveStaffDOB(): String = prefs.getString(KEY_ACTIVE_STAFF_DOB, null) ?: ""
    fun getActiveStaffGender(): String = prefs.getString(KEY_ACTIVE_STAFF_GENDER, null) ?: ""
    fun getActiveStaffPhone(): String = prefs.getString(KEY_ACTIVE_STAFF_PHONE, null) ?: ""
    fun getActiveStaffStationType(): String = prefs.getString(KEY_ACTIVE_STAFF_STATION_TYPE, null) ?: ""

    fun saveActiveStaffProfile(
        profileId: String,
        name: String,
        sessionToken: String,
        employeeId: String = "",
        dob: String = "",
        gender: String = "",
        phone: String = "",
        stationType: String = ""
    ) {
        prefs.edit()
            .putString(KEY_ACTIVE_STAFF_PROFILE_ID, profileId)
            .putString(KEY_ACTIVE_STAFF_NAME, name)
            .putString(KEY_ACTIVE_STAFF_SESSION_TOKEN, sessionToken)
            .putString(KEY_ACTIVE_STAFF_EMPLOYEE_ID, employeeId)
            .putString(KEY_ACTIVE_STAFF_DOB, dob)
            .putString(KEY_ACTIVE_STAFF_GENDER, gender)
            .putString(KEY_ACTIVE_STAFF_PHONE, phone)
            .putString(KEY_ACTIVE_STAFF_STATION_TYPE, stationType)
            .apply()
    }

    fun clearActiveStaffProfile() {
        prefs.edit()
            .remove(KEY_ACTIVE_STAFF_PROFILE_ID)
            .remove(KEY_ACTIVE_STAFF_NAME)
            .remove(KEY_ACTIVE_STAFF_SESSION_TOKEN)
            .remove(KEY_ACTIVE_STAFF_EMPLOYEE_ID)
            .remove(KEY_ACTIVE_STAFF_DOB)
            .remove(KEY_ACTIVE_STAFF_GENDER)
            .remove(KEY_ACTIVE_STAFF_PHONE)
            .remove(KEY_ACTIVE_STAFF_STATION_TYPE)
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
        private const val KEY_ACADEMIC_LEVEL  = "academic_level"
        private const val KEY_COURSE_STRAND   = "course_or_strand"
        private const val KEY_SECTION_NUMBER  = "section_number"
        private const val KEY_RELIGION        = "religion"
        private const val KEY_DATE_OF_BIRTH   = "date_of_birth"
        // SOS
        private const val KEY_SOS_SETUP       = "sos_setup_completed"
        private const val KEY_EC_NAME         = "emergency_contact_name"
        private const val KEY_EC_PHONE        = "emergency_contact_phone"
        private const val KEY_BLOOD_TYPE      = "blood_type"
        private const val KEY_FULL_NAME       = "full_name"
        private const val KEY_ALLERGIES       = "allergies"
        private const val KEY_CONDITIONS      = "conditions"
        // Staff profiles
        private const val KEY_ACTIVE_STAFF_PROFILE_ID = "active_staff_profile_id"
        private const val KEY_ACTIVE_STAFF_NAME = "active_staff_name"
        private const val KEY_ACTIVE_STAFF_SESSION_TOKEN = "active_staff_session_token"
        private const val KEY_ACTIVE_STAFF_EMPLOYEE_ID = "active_staff_employee_id"
        private const val KEY_ACTIVE_STAFF_DOB = "active_staff_dob"
        private const val KEY_ACTIVE_STAFF_GENDER = "active_staff_gender"
        private const val KEY_ACTIVE_STAFF_PHONE = "active_staff_phone"
        private const val KEY_ACTIVE_STAFF_STATION_TYPE = "active_staff_station_type"
    }
}
