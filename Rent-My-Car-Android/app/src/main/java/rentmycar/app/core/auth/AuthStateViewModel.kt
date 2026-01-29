package rentmycar.app.core.auth

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import rentmycar.app.domain.repository.AuthRepository

/**
 * ViewModel to manage global authentication state
 * Used to determine the initial navigation destination
 */
class AuthStateViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    // Always start with false - user must login manually each time the app starts
    private val _isAuthenticated = MutableStateFlow(false)
    val isAuthenticated: StateFlow<Boolean> = _isAuthenticated.asStateFlow()

    /**
     * Check if user is currently logged in
     */
    fun isLoggedIn(): Boolean = authRepository.isLoggedIn()

    /**
     * Update auth state after login
     */
    fun setAuthenticated(authenticated: Boolean) {
        _isAuthenticated.value = authenticated
    }
}
