package rentmycar.app.presentation.profile

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import rentmycar.app.core.network.NetworkResult
import rentmycar.app.core.storage.UserManager
import rentmycar.app.domain.model.User
import rentmycar.app.domain.usecase.UpdateProfileUseCase
import rentmycar.app.presentation.common.BaseUiState
import rentmycar.app.presentation.common.BaseViewModel

/**
 * ViewModel for Profile Edit screen
 * Handles profile update functionality
 */
// ViewModel for edit profile
class ProfileEditViewModel(
    // Used to save profile
    private val updateProfileUseCase: UpdateProfileUseCase,
    // Used to get and save user
    private val userManager: UserManager
) : BaseViewModel<ProfileEditUiState>() {

    // Holds screen state
    override val _uiState = MutableStateFlow(ProfileEditUiState())

    // Runs when screen opens
    init {
        loadUserData()
    }
    // Get user data
    private fun loadUserData() {
        viewModelScope.launch {
            // App is loading
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                // Get user
                val user = userManager.getUser()
                // Save user in state
                _uiState.value = _uiState.value.copy(
                    user = user,
                    isLoading = false
                )
            } catch (e: Exception) {
                // Stop loading and show error
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Profile load error"
                )
            }
        }
    }
    // Load user again
    fun reloadUserData() {
        loadUserData()
    }
    // Save new profile data
    fun updateProfile(
        username: String,
        email: String
    ) {
        // Get user id
        val userId = _uiState.value.user?.id ?: return
        viewModelScope.launch {
            // Start saving
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                error = null
            )
            // Send data to server
            val result = updateProfileUseCase(
                userId = userId,
                username = username,
                email = email
            )

            when (result) {
                // Save OK
                is NetworkResult.Success -> {
                    // Save user locally
                    userManager.saveUser(result.data)
                    // Update state
                    _uiState.value = _uiState.value.copy(
                        user = result.data,
                        isSaving = false,
                        updateSuccess = true
                    )
                }
                // Save failed
                is NetworkResult.Error -> {
                    // Stop saving and show error
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        error = result.message
                    )
                }
                // Still saving
                is NetworkResult.Loading -> {
                    // Nothing to do
                }
            }
        }
    }

    // Remove error text
    override fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
    // Reset success flag
    fun resetUpdateSuccess() {
        _uiState.value = _uiState.value.copy(updateSuccess = false)
    }
}
// State for edit profile screen
data class ProfileEditUiState(
    // User info
    val user: User? = null,
    // True when loading
    override val isLoading: Boolean = true,

    // True when saving
    val isSaving: Boolean = false,

    // Error text
    override val error: String? = null,

    // True when save is OK
    val updateSuccess: Boolean = false
) : BaseUiState
