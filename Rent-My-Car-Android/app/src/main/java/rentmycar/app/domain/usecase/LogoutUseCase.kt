package rentmycar.app.domain.usecase

import rentmycar.app.domain.repository.AuthRepository

/**
 * Use case for user logout
 */
class LogoutUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke() {
        authRepository.logout()
    }
}
