package rentmycar.app.core.utils

import android.util.Patterns

/**
 * Utility object for input validation
 */
object ValidationUtils {

    /**
     * Validate email format
     */
    fun isValidEmail(email: String): Boolean {
        return email.isNotBlank() && Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    /**
     * Validate password
     * Requirements: Min 8 characters, at least one letter and one number
     */
    fun isValidPassword(password: String): Boolean {
        if (password.length < Constants.MIN_PASSWORD_LENGTH) return false
        if (password.length > Constants.MAX_PASSWORD_LENGTH) return false
        
        val hasLetter = password.any { it.isLetter() }
        val hasDigit = password.any { it.isDigit() }
        
        return hasLetter && hasDigit
    }

    /**
     * Get password validation error message
     */
    fun getPasswordError(password: String): String? {
        return when {
            password.isEmpty() -> "Password is required"
            password.length < Constants.MIN_PASSWORD_LENGTH ->
                "Password must be at least ${Constants.MIN_PASSWORD_LENGTH} characters"
            password.length > Constants.MAX_PASSWORD_LENGTH ->
                "Password must not exceed ${Constants.MAX_PASSWORD_LENGTH} characters"
            !password.any { it.isLetter() } -> "Password must contain at least one letter"
            !password.any { it.isDigit() } -> "Password must contain at least one number"
            else -> null
        }
    }

    /**
     * Validate phone number (basic validation)
     */
    fun isValidPhoneNumber(phone: String): Boolean {
        val cleanPhone = phone.replace(Regex("[\\s-()]"), "")
        return cleanPhone.length in 10..15 && cleanPhone.all { it.isDigit() || it == '+' }
    }

    /**
     * Validate name (letters, spaces, hyphens only)
     */
    fun isValidName(name: String): Boolean {
        if (name.length < Constants.MIN_NAME_LENGTH) return false
        if (name.length > Constants.MAX_NAME_LENGTH) return false
        return name.matches(Regex("^[a-zA-Z\\s-]+$"))
    }

    /**
     * Validate price (must be positive number)
     */
    fun isValidPrice(price: String): Boolean {
        return price.toDoubleOrNull()?.let { it > 0 } ?: false
    }

    /**
     * Validate required field
     */
    fun isNotEmpty(value: String): Boolean {
        return value.isNotBlank()
    }
}
