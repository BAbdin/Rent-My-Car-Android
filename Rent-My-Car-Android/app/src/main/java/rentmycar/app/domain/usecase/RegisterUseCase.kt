package rentmycar.app.domain.usecase

import rentmycar.app.core.network.NetworkResult
import rentmycar.app.domain.model.User
import rentmycar.app.domain.repository.AuthRepository
import rentmycar.app.core.utils.ValidationUtils

/**
 * Use case for user registration
 * Backend requires username, email, and password
 */
class RegisterUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(
        username: String,
        email: String,
        password: String
    ): NetworkResult<User> {
        // Validate username
        if (username.isBlank()) {
            return NetworkResult.Error("Username cannot be empty")
        }
        
        if (username.length < 3) {
            return NetworkResult.Error("Username must be at least 3 characters")
        }
        
        // Validate email
        if (!ValidationUtils.isValidEmail(email)) {
            return NetworkResult.Error("Invalid email format")
        }
        
        // Validate password
        if (!ValidationUtils.isValidPassword(password)) {
            return NetworkResult.Error("Password must be at least 8 characters")
        }
        
        // Proceed with registration
        return authRepository.register(username, email, password)
    }
}
