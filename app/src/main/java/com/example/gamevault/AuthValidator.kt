package com.example.gamevault

/**
 * Utility object for validating user authentication input (email, password, username).
 */
object AuthValidator {

    private val EMAIL_REGEX = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\$".toRegex()

    fun isValidEmail(email: String): Boolean {
        return email.isNotBlank() && EMAIL_REGEX.matches(email)
    }

    fun isPasswordStrong(password: String): Boolean {
        return password.length >= 8 &&
                password.any { it.isDigit() } &&
                password.any { !it.isLetterOrDigit() }
    }

    fun isValidUsername(username: String): Boolean {
        return username.trim().length >= 2
    }
}
