package rentmycar.app.data.api

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.plugins.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import rentmycar.app.data.dto.*

/**
 * Authentication API client using Ktor
 */ 
class AuthApi(private val client: HttpClient) {

    /**
     * Login with username and password
     * This function sends login data to the server
     * The server sends back a token and user data
     */
    suspend fun login(request: LoginRequest): AuthResponse {
        val response: HttpResponse = client.post("login") {
            setBody(request)
        }
        // If login is not successful, throw an error
        if (!response.status.isSuccess()) {
            throw ResponseException(response, response.bodyAsText())
        }
        // Login is successful, return the response
        return response.body()
    }

    /**
     * Register a new user
     * This function sends new user data to the server
     * On success, the server sends no data back
     */
    suspend fun register(request: CreateUserRequest) {
        val response: HttpResponse = client.post("register") {
            setBody(request)
        }

        if (!response.status.isSuccess()) {
            throw ResponseException(response, response.bodyAsText())
        }
        // Backend returns 201 with no body
    }

    /**
     * Update user data
     * This function updates the user name and email
     * The server sends no data back
     */
    suspend fun updateUser(userId: Int, request: UpdateUserRequest) {
        val response: HttpResponse = client.put("users/$userId") {
            setBody(request)
        }

        if (!response.status.isSuccess()) {
            throw ResponseException(response, response.bodyAsText())
        }
        // Backend returns 200 OK with no body
    }

    /**
     * Get user by ID
     * This function gets user data from the server
     * The server sends user data back
     */
    suspend fun getUser(userId: Int): UserDto {
        val response: HttpResponse = client.get("users/$userId")

        if (!response.status.isSuccess()) {
            throw ResponseException(response, response.bodyAsText())
        }

        return response.body()
    }
}
