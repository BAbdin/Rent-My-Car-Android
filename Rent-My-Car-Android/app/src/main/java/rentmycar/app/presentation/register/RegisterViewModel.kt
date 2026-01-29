package rentmycar.app.presentation.register

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import rentmycar.app.core.network.NetworkResult
import rentmycar.app.core.storage.UserManager
import rentmycar.app.domain.model.User
import rentmycar.app.domain.usecase.RegisterUseCase
import rentmycar.app.presentation.common.BaseUiState
import rentmycar.app.presentation.common.BaseViewModel

/**
 * UI state for register screen
 */

//keeps stat for the register
data class RegisterUiState(
    // True when the app is busy
    override val isLoading: Boolean = false,
    // Error text when register fails
    override val error: String? = null,
    // User data when register is successful
    val user: User? = null,
    // geve it of the user succes is register
    val isRegistered: Boolean = false
) : BaseUiState

/**
 * ViewModel for register screen
 * what happend if you clik on the register
 */
class RegisterViewModel(
    // Sends register data to the server
    private val registerUseCase: RegisterUseCase,
    // Saves the user on the phone
    private val userManager: UserManager
) : BaseViewModel<RegisterUiState>() {
// Keeps the screen data
    override val _uiState = MutableStateFlow(RegisterUiState())

    /**
     * Register a new user with username, email, and password
     */
    fun register(
        username: String,
        email: String,
        password: String
    ) {
        viewModelScope.launch {
            // Start loading and clear old error
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            // Try the user to register  by asking the server
            when (val result = registerUseCase(username, email, password)) {
                // If registration is successful
                is NetworkResult.Success -> {
                    // Save user data to local storage
                    userManager.saveUser(result.data)
                    // Update the screen: register done
                    _uiState.value = RegisterUiState(
                        isLoading = false,
                        user = result.data,
                        error = null,
                        isRegistered = true
                    )
                }  // If registration failed
                is NetworkResult.Error -> {
                    // Stop loading and show error
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }// If still loading
                is NetworkResult.Loading -> {
                    // Keep showing loading
                    _uiState.value = _uiState.value.copy(isLoading = true)
                }
            }
        }
    }
    // Remove the error message from the screen
    override fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    /**
     * Reset state - if you want to make new account this make te field empty
     */
    fun resetState() {
        _uiState.value = RegisterUiState()
    }
}
