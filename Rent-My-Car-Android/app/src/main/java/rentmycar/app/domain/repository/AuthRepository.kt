package rentmycar.app.domain.repository

import rentmycar.app.core.network.NetworkResult
import rentmycar.app.domain.model.User

interface AuthRepository {
    suspend fun login(username: String, password: String): NetworkResult<User>
    suspend fun register(username: String, email: String, password: String): NetworkResult<User>
    suspend fun updateUser(userId: Int, username: String, email: String): NetworkResult<User>
    suspend fun logout()
    fun isLoggedIn(): Boolean
}
