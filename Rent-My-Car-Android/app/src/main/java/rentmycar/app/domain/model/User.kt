package rentmycar.app.domain.model

/**
 * Domain model representing a user
 * Matches backend User entity structure
 */
data class User(
    val id: Int,
    val username: String,
    val email: String,
    val bonusPoints: Int,
    val role: String
)
