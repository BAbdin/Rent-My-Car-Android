package rentmycar.app.presentation.login

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import rentmycar.app.core.network.NetworkResult
import rentmycar.app.core.storage.UserManager
import rentmycar.app.domain.model.User
import rentmycar.app.domain.usecase.LoginUseCase
import rentmycar.app.presentation.common.BaseUiState
import rentmycar.app.presentation.common.BaseViewModel

/**
 * UI state for login screen
 *///keeps stat for the register
data class LoginUiState(
    // True when the app is busy with login
    override val isLoading: Boolean = false,
    // Error text when login is wrong
    override val error: String? = null,
    // User data when login is correct
    val user: User? = null,
    // True when the user is logged in
    val isLoggedIn: Boolean = false
) : BaseUiState

/**
 * ViewModel for login screen
 * what happend if you clik on the register
 */
class LoginViewModel(
    // Checks the login
    private val loginUseCase: LoginUseCase,
    // Saves the user on the phone
    private val userManager: UserManager
) : BaseViewModel<LoginUiState>() {
    // Keeps the login status
    override val _uiState = MutableStateFlow(LoginUiState())

    // Start login with username and password
    fun login(username: String, password: String) {
        viewModelScope.launch {
            // Start loading en clear old error
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            // Remove old user data
            userManager.clearUser()
            // try  the user to login by asking the server
            when (val result = loginUseCase(username, password)) {
                // If login is successful
                is NetworkResult.Success -> {
                    // Save the user data on the phone
                    userManager.saveUser(result.data)
                    // Get the newest user data
                    val freshUser = userManager.getUser()
                    // Login is correct, user is logged in
                    _uiState.value = LoginUiState(
                        isLoading = false,
                        user = freshUser,
                        error = null,
                        isLoggedIn = true
                    )
                }
                // Login failed
                is NetworkResult.Error -> {
                    // Update the screen data
                    _uiState.value = _uiState.value.copy(
                        // Stop loading
                        isLoading = false,
                        // Show error message on screen
                        error = result.message
                    )
                }
                // If still loading
                is NetworkResult.Loading -> {
                    _uiState.value = _uiState.value.copy(isLoading = true)
                }
            }
        }
    }

    // Remove the error text
    override fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    // Reset everything when the screen opens again
    fun resetState() {
        _uiState.value = LoginUiState()
    }
}
