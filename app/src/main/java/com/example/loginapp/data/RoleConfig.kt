package com.example.loginapp.data

/**
 * Role configuration for MedKit application.
 * 
 * SECURITY: Authoritative roles are determined by Firebase custom claims set server-side.
 * Email-based role detection is ONLY used for initial OTP bypass decision during login.
 * 
 * After authentication, trusted roles must be retrieved from Firebase ID token custom claims
 * and stored via SessionManager.saveTrustedRole().
 * 
 * Navigation and authorization decisions must use SessionManager.getTrustedRole(),
 * NOT these hardcoded email lists.
 */
object RoleConfig {

    /**
     * TEMPORARY: Hardcoded emails for OTP bypass detection only.
     * These determine whether to skip OTP during initial login.
     * 
     * ACTUAL AUTHORIZATION: Determined by Firebase custom claims after authentication.
     * Super Admin must set roles via backend /admin/users/{uid}/role endpoint.
     */
    val GUARD_EMAILS = setOf(
        "medkit.guards@gmail.com"
    )

    val NURSE_EMAILS = setOf(
        "medkit.nurse@gmail.com"
    )

    val SUPER_ADMIN_EMAILS = setOf(
        "miladybug0625@gmail.com"
    )

    enum class UserRole {
        STUDENT,
        GUARD,
        NURSE,
        SUPER_ADMIN
    }

    /**
     * Resolve TEMPORARY role hint from email address for OTP bypass decision only.
     * 
     * SECURITY WARNING: This is NOT authoritative for permissions.
     * After login, use SessionManager.getTrustedRole() which reads from Firebase custom claims.
     * 
     * @param email User's email address
     * @return Role hint for OTP bypass decision
     */
    fun resolveRoleForEmail(email: String): UserRole {
        val lowercaseEmail = email.trim().lowercase()
        return when {
            lowercaseEmail in SUPER_ADMIN_EMAILS -> UserRole.SUPER_ADMIN
            lowercaseEmail in GUARD_EMAILS -> UserRole.GUARD
            lowercaseEmail in NURSE_EMAILS -> UserRole.NURSE
            else -> UserRole.STUDENT
        }
    }

    /**
     * Alias for resolveRoleForEmail for backward compatibility.
     */
    fun getRoleForEmail(email: String): UserRole = resolveRoleForEmail(email)
    
    /**
     * Get trusted role from SessionManager (Firebase custom claims).
     * This is the AUTHORITATIVE source for user permissions.
     * 
     * @param sessionManager Session manager instance
     * @return Trusted role from Firebase custom claims
     */
    fun getTrustedRole(sessionManager: SessionManager): UserRole {
        val roleString = sessionManager.getTrustedRole()
        return when (roleString.uppercase()) {
            "SUPER_ADMIN" -> UserRole.SUPER_ADMIN
            "GUARD" -> UserRole.GUARD
            "NURSE" -> UserRole.NURSE
            "STUDENT" -> UserRole.STUDENT
            else -> UserRole.STUDENT // Default to student if unrecognized
        }
    }
}
