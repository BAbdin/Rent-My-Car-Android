package rentmycar.app.domain.usecase

import rentmycar.app.core.network.NetworkResult
import rentmycar.app.domain.model.User
import rentmycar.app.domain.repository.AuthRepository
import rentmycar.app.core.utils.ValidationUtils

/**
 * Use case for updating user profile
 * Backend only supports updating username and email
 */
class UpdateProfileUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(
        userId: Int,
        username: String,
        email: String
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
        
        return authRepository.updateUser(
            userId = userId,
            username = username,
            email = email
        )
    }
}
