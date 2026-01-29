package rentmycar.app.core.network

import io.ktor.client.plugins.*
import io.ktor.client.statement.*
import kotlinx.serialization.SerializationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
private data class ErrorResponse(
    val error: String? = null,
    val message: String? = null
)

class ErrorHandler(
    private val json: Json
) {
    suspend fun <T> handleRequest(request: suspend () -> T): NetworkResult<T> {
        return try {
            val result = request()
            NetworkResult.Success(result)
        } catch (e: ResponseException) {
            val errorMessage = parseErrorMessage(e.response)
            NetworkResult.Error(errorMessage ?: "Request failed", e.response.status.value)
        } catch (e: SerializationException) {
            // This happens when response structure doesn't match expected model
            NetworkResult.Error("Invalid response format")
        } catch (e: Exception) {
            NetworkResult.Error(e.message ?: "Network error occurred")
        }
    }

    private suspend fun parseErrorMessage(response: HttpResponse): String? {
        val errorBody = response.bodyAsText()
        
        return try {
            // Try to parse as ProblemDetails first (backend error format)
            val problemDetails = json.decodeFromString<ProblemDetails>(errorBody)
            problemDetails.detail ?: problemDetails.title
        } catch (e: Exception) {
            // Fallback: try simple error response
            try {
                val errorResponse = json.decodeFromString<ErrorResponse>(errorBody)
                errorResponse.message ?: errorResponse.error
            } catch (e2: Exception) {
                // If both fail, return generic message based on status
                getGenericErrorMessage(response.status.value)
            }
        }
    }    private fun getGenericErrorMessage(statusCode: Int): String {
        return when (statusCode) {
            400 -> "Invalid request"
            401 -> "Invalid email or password"
            403 -> "Access denied"
            404 -> "Not found"
            409 -> "Cannot delete - item has active reservations"
            422 -> "Invalid data"
            500 -> "Server error occurred"
            else -> "Request failed"
        }
    }
}

@Serializable
private data class ProblemDetails(
    val type: String? = null,
    val title: String? = null,
    val status: Int? = null,
    val detail: String? = null,
    val instance: String? = null
)