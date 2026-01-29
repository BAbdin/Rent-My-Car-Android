package rentmycar.app.core.storage

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import rentmycar.app.domain.model.User

/**
 * Manager for storing and retrieving user data securely
 * Uses EncryptedSharedPreferences for sensitive user information
 */
class UserManager(context: Context) {

    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val sharedPreferences: SharedPreferences = EncryptedSharedPreferences.create(
        context,
        "user_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    companion object {
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USERNAME = "username"
        private const val KEY_EMAIL = "email"
        private const val KEY_BONUS_POINTS = "bonus_points"
        private const val KEY_ROLE = "role"
    }

    /**
     * Save user data to encrypted storage
     */
    suspend fun saveUser(user: User) {
        sharedPreferences.edit().apply {
            putInt(KEY_USER_ID, user.id)
            putString(KEY_USERNAME, user.username)
            putString(KEY_EMAIL, user.email)
            putInt(KEY_BONUS_POINTS, user.bonusPoints)
            putString(KEY_ROLE, user.role)
            apply()
        }
    }

    /**
     * Get user data from encrypted storage
     * Returns null if no user is stored
     */
    suspend fun getUser(): User? {
        val userId = sharedPreferences.getInt(KEY_USER_ID, -1)
        if (userId == -1) return null

        return User(
            id = userId,
            username = sharedPreferences.getString(KEY_USERNAME, "") ?: "",
            email = sharedPreferences.getString(KEY_EMAIL, "") ?: "",
            bonusPoints = sharedPreferences.getInt(KEY_BONUS_POINTS, 0),
            role = sharedPreferences.getString(KEY_ROLE, "USER") ?: "USER"
        )
    }

    /**
     * Clear all user data from storage
     */
    suspend fun clearUser() {
        sharedPreferences.edit().clear().apply()
    }

    /**
     * Check if a user is currently stored
     */
    fun hasUser(): Boolean {
        return sharedPreferences.getInt(KEY_USER_ID, -1) != -1
    }
}
