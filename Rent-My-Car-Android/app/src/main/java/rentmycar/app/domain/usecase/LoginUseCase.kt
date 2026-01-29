package rentmycar.app.domain.usecase

import rentmycar.app.core.network.NetworkResult
import rentmycar.app.domain.model.User
import rentmycar.app.domain.repository.AuthRepository

/**
 * Use case for user login
 * Backend accepts username for authentication
 */
class LoginUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(username: String, password: String): NetworkResult<User> {
        // Validate username
        if (username.isBlank()) {
            return NetworkResult.Error("Username cannot be empty")
        }

        // Validate password
        if (password.isBlank()) {
            return NetworkResult.Error("Password cannot be empty")
        }

        // Proceed with login
        return authRepository.login(username, password)
    }
}
