package com.example.loginapp.util

/** Small validation helpers shared by the login and sign-up screens. */
object Validation {

    fun usernameError(username: String): String? = when {
        username.isBlank() -> "Username is required."
        username.trim().length < 3 -> "Username must be at least 3 characters."
        else -> null
    }

    /** Generic "required identifier" check used for Student ID and School ID. */
    fun requiredIdError(value: String, fieldName: String): String? = when {
        value.isBlank() -> "$fieldName is required."
        value.trim().length < 2 -> "$fieldName must be at least 2 characters."
        else -> null
    }

    fun passwordError(password: String): String? = when {
        password.isBlank() -> "Password is required."
        password.length < 6 -> "Password must be at least 6 characters."
        else -> null
    }

    fun confirmPasswordError(password: String, confirm: String): String? = when {
        confirm.isBlank() -> "Please confirm your password."
        confirm != password -> "Passwords do not match."
        else -> null
    }

    /**
     * Validates Philippine mobile numbers:
     * - +63 followed by exactly 10 digits (e.g., +639171234567), OR
     * - Exactly 10 digits without leading zero (e.g., 9171234567)
     */
    fun phoneError(phone: String): String? {
        val trimmed = phone.trim()
        return when {
            trimmed.isBlank() -> null  // Allow empty (optional field)
            trimmed.matches(Regex("^\\+639\\d{9}$")) -> null  // +639XXXXXXXXX (13 chars)
            trimmed.matches(Regex("^9\\d{9}$")) -> null       // 9XXXXXXXXX (10 chars)
            else -> "Enter +63 followed by 10 digits, or a 10-digit mobile number"
        }
    }

    /**
     * Filters input to digits and optional leading '+' for phone fields.
     * Enforces max length: 13 if starts with '+', otherwise 10.
     */
    fun filterPhoneInput(input: String): String {
        val hasPlus = input.startsWith("+")
        val filtered = if (hasPlus) {
            "+" + input.drop(1).filter { it.isDigit() }
        } else {
            input.filter { it.isDigit() }
        }
        val maxLen = if (filtered.startsWith("+")) 13 else 10
        return filtered.take(maxLen)
    }
}
