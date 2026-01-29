
package rentmycar.app.data.repository

import rentmycar.app.core.network.ErrorHandler
import rentmycar.app.core.network.NetworkResult
import rentmycar.app.core.storage.TokenManager
import rentmycar.app.core.storage.UserManager
import rentmycar.app.data.api.AuthApi
import rentmycar.app.data.dto.*
import rentmycar.app.data.mapper.UserMapper
import rentmycar.app.domain.model.User
import rentmycar.app.domain.repository.AuthRepository

/**
 * Implementation of authentication repository using Ktor Client
 */
class AuthRepositoryImpl(
    private val authApi: AuthApi,
    private val tokenManager: TokenManager,
    private val userManager: UserManager,
    private val userMapper: UserMapper,
    private val errorHandler: ErrorHandler
) : AuthRepository {

    override suspend fun login(username: String, password: String): NetworkResult<User> {
        // Clear any old session data before new login
        tokenManager.clearTokens()
        userManager.clearUser()
        
        return errorHandler.handleRequest {
            val authResponse = authApi.login(LoginRequest(username, password))
            // Save single token (backend doesn't provide refresh token)
            tokenManager.saveToken(authResponse.token)
            // Save user data locally
            val user = userMapper.toDomain(authResponse.user)
            userManager.saveUser(user)
            user
        }
    }

    override suspend fun register(
        username: String,
        email: String,
        password: String
    ): NetworkResult<User> {
        // Register user (backend returns 201 with no body)
        val registerResult = errorHandler.handleRequest {
            authApi.register(CreateUserRequest(username, email, password))
        }

        // Registration successful, now login to get token and user data
        return if (registerResult is NetworkResult.Success) {
            login(username, password)
        } else {
            NetworkResult.Error((registerResult as NetworkResult.Error).message)
        }
    }

    override suspend fun updateUser(
        userId: Int,
        username: String,
        email: String
    ): NetworkResult<User> {
        return errorHandler.handleRequest {
            val request = UpdateUserRequest(
                username = username,
                email = email
            )
            // Update user (returns no body)
            authApi.updateUser(userId, request)
            // Fetch updated user data
            val userDto = authApi.getUser(userId)
            userMapper.toDomain(userDto)
        }
    }

    override suspend fun logout() {
        tokenManager.clearTokens()
        userManager.clearUser()
    }

    override fun isLoggedIn(): Boolean {
        return tokenManager.isLoggedIn()
    }
}
