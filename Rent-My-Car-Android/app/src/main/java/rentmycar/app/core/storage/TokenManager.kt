
package rentmycar.app.core.storage

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import kotlin.time.Clock
/**
 * Manager for securely storing and retrieving JWT tokens
 * Uses EncryptedSharedPreferences for secure token storage
 *
 * @param context Application context
 */
class TokenManager(context: Context) {

    private val sharedPreferences: SharedPreferences

    init {
        // Create MasterKey for encryption
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        // Create EncryptedSharedPreferences instance
        sharedPreferences = EncryptedSharedPreferences.create(
            context,
            PREFS_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    /**
     * Save JWT token securely
     * Backend provides a single token (no refresh token)
     *
     * @param token JWT access token
     * @param expiresIn Token expiry time in seconds (optional, defaults to 24 hours)
     */
    fun saveToken(
        token: String,
        expiresIn: Long? = null
    ) {
        println("TokenManager.saveToken() - token: ${token.take(20)}..., expiresIn: $expiresIn")
        sharedPreferences.edit().apply {
            putString(KEY_ACCESS_TOKEN, token)

            // Calculate and store token expiry timestamp
            // Backend tokens expire in 24 hours by default
            val expiry = expiresIn ?: (24 * 60 * 60L) // 24 hours in seconds
            val expiryTime = Clock.System.now().toEpochMilliseconds() + (expiry * 1000)
            putLong(KEY_TOKEN_EXPIRY, expiryTime)
            println("TokenManager.saveToken() - set expiry to: $expiryTime")

            apply()
        }
    }

    /**
     * Retrieve access token
     *
     * @return Access token or null if not available
     */
    fun getAccessToken(): String? {
        return sharedPreferences.getString(KEY_ACCESS_TOKEN, null)
    }

    /**
     * Check if access token is expired
     * Includes a 5-minute buffer for preemptive handling
     *
     * @return true if token is expired, false otherwise
     */
    fun isTokenExpired(): Boolean {
        val expiryTime = sharedPreferences.getLong(KEY_TOKEN_EXPIRY, 0L)
        if (expiryTime == 0L) {
            return false // No expiry time stored
        }

        // Add buffer time to handle token before it expires
        val bufferTime = 5 * 60 * 1000 // 5 minutes in milliseconds
        val currentTime = Clock.System.now().toEpochMilliseconds()
        return currentTime + bufferTime >= expiryTime
    }

    /**
     * Check if user is logged in (has valid tokens)
     *
     * @return true if user is logged in, false otherwise
     */
    fun isLoggedIn(): Boolean {
        val accessToken = getAccessToken()
        val result = accessToken != null
        println("TokenManager.isLoggedIn() - accessToken: ${accessToken?.take(20)}..., result: $result")
        return result
    }

    /**
     * Clear all stored tokens (logout)
     * Call this when user logs out or token becomes invalid
     */
    fun clearTokens() {
        println("TokenManager.clearTokens() - clearing all tokens")
        sharedPreferences.edit().apply {
            remove(KEY_ACCESS_TOKEN)
            remove(KEY_TOKEN_EXPIRY)
            apply()
        }
    }

    companion object {
        private const val PREFS_NAME = "rent_my_car_secure_prefs"
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_TOKEN_EXPIRY = "token_expiry"
    }
}
