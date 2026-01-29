package rentmycar.app.presentation.profile

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import rentmycar.app.core.storage.UserManager
import rentmycar.app.domain.model.User
import rentmycar.app.domain.usecase.LogoutUseCase
import rentmycar.app.presentation.common.BaseUiState
import rentmycar.app.presentation.common.BaseViewModel

/**
 * ViewModel for Profile screen
 * Handles user data loading and logout functionality
 */
// ViewModel for profile screen
// ViewModel for profile page
class ProfileViewModel(
    // Logout the user
    private val logoutUseCase: LogoutUseCase,

    // Get and remove user data
    private val userManager: UserManager
) : BaseViewModel<ProfileUiState>() {

    // Screen data
    override val _uiState = MutableStateFlow(ProfileUiState())

    // Start when screen opens
    init {
        loadUserData()
    }

    // Get user from phone
    fun loadUserData() {
        viewModelScope.launch {

            // App is loading
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null
            )

            try {
                // Read saved user
                val user = userManager.getUser()

                // Put user in screen data
                _uiState.value = _uiState.value.copy(
                    user = user,
                    isLoading = false
                )
            } catch (e: Exception) {

                // Show error
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Profile load error"
                )
            }
        }
    }

    // Logout user
    fun logout() {
        viewModelScope.launch {

            // Clear login info
            logoutUseCase()

            // Remove user from phone
            userManager.clearUser()
        }
    }

    // Clear error text
    override fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}


// Screen state
data class ProfileUiState(
    // User data
    val user: User? = null,

    // Loading yes or no
    override val isLoading: Boolean = true,

    // Error text
    override val error: String? = null
) : BaseUiState

