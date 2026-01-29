package rentmycar.app.core.utils

import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

/**
 * Extension functions for common operations
 */

// Context extensions
fun Context.showToast(message: String, duration: Int = Toast.LENGTH_SHORT) {
    Toast.makeText(this, message, duration).show()
}

// String extensions
fun String.isValidEmail(): Boolean {
    return ValidationUtils.isValidEmail(this)
}

fun String.isValidPassword(): Boolean {
    return ValidationUtils.isValidPassword(this)
}

fun String.isValidPhoneNumber(): Boolean {
    return ValidationUtils.isValidPhoneNumber(this)
}

fun String.isValidName(): Boolean {
    return ValidationUtils.isValidName(this)
}

// Double extensions
fun Double.toEuroString(): String {
    return PriceUtils.formatToEuro(this)
}

// Int extensions
fun Int.pluralize(singular: String, plural: String): String {
    return if (this == 1) "$this $singular" else "$this $plural"
}

// List extensions
fun <T> List<T>.isNotNullOrEmpty(): Boolean {
    return this.isNotEmpty()
}
