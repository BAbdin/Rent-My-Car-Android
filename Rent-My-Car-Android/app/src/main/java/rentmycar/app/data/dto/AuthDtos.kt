package rentmycar.app.data.dto

import kotlinx.serialization.Serializable

/**
 * Login request - backend expects username for authentication
 */
@Serializable
data class LoginRequest(
    val username: String,
    val password: String
)

/**
 * Registration request - matches backend CreateUserRequest
 */
@Serializable
data class CreateUserRequest(
    val username: String,
    val email: String,
    val password: String
)

/**
 * Auth response from backend - contains single token (no refresh token)
 */
@Serializable
data class AuthResponse(
    val token: String,
    val user: UserDto
)

/**
 * User DTO matching backend UserResponse
 */
@Serializable
data class UserDto(
    val id: Int,
    val username: String,
    val email: String,
    val bonusPoints: Int,
    val role: String
)

/**
 * Request to update user profile
 * Backend requires both username and email
 */
@Serializable
data class UpdateUserRequest(
    val username: String,
    val email: String
)
