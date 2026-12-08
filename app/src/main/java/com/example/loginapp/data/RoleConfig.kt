package com.example.loginapp.data

/**
 * Hardcoded role assignments based on email addresses.
 * Guards, Nurses, and Super Admins bypass OTP verification.
 */
object RoleConfig {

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
     * Resolve user role from email address (case-insensitive).
     */
    fun resolveRoleForEmail(email: String): UserRole {
        val lowercaseEmail = email.trim().lowercase()
        return when {
            lowercaseEmail in GUARD_EMAILS -> UserRole.GUARD
            lowercaseEmail in NURSE_EMAILS -> UserRole.NURSE
            lowercaseEmail in SUPER_ADMIN_EMAILS -> UserRole.SUPER_ADMIN
            else -> UserRole.STUDENT
        }
    }

    /**
     * Alias for resolveRoleForEmail for backward compatibility.
     */
    fun getRoleForEmail(email: String): UserRole = resolveRoleForEmail(email)
}
