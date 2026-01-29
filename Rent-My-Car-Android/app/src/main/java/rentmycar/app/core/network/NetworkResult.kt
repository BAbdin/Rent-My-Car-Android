package rentmycar.app.core.network

/**
 * A sealed class that represents the result of a network operation
 * Used to handle success, error, and loading states in a type-safe manner
 *
 * @param T The type of data returned on success
 */
sealed class NetworkResult<out T> {
    /**
     * Represents a successful network operation
     * @param data The data returned from the operation
     */
    data class Success<out T>(val data: T) : NetworkResult<T>()

    /**
     * Represents a failed network operation
     * @param message Error message describing what went wrong
     * @param code Optional HTTP error code
     */
    data class Error(val message: String, val code: Int? = null) : NetworkResult<Nothing>()

    /**
     * Represents an ongoing network operation
     */
    data object Loading : NetworkResult<Nothing>()
}

/**
 * Extension function to check if the result is successful
 */
fun <T> NetworkResult<T>.isSuccess(): Boolean = this is NetworkResult.Success

/**
 * Extension function to check if the result is an error
 */
fun <T> NetworkResult<T>.isError(): Boolean = this is NetworkResult.Error

/**
 * Extension function to check if the result is loading
 */
fun <T> NetworkResult<T>.isLoading(): Boolean = this is NetworkResult.Loading

/**
 * Extension function to get data or null
 */
fun <T> NetworkResult<T>.getDataOrNull(): T? = when (this) {
    is NetworkResult.Success -> data
    else -> null
}
