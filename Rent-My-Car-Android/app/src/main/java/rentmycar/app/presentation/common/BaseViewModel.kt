package rentmycar.app.presentation.common

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Base ViewModel with common UI state handling
 */
abstract class BaseViewModel<S : BaseUiState> : ViewModel() {
    
    protected abstract val _uiState: MutableStateFlow<S>
    val uiState: StateFlow<S> get() = _uiState.asStateFlow()
    
    /**
     * Clear error message
     */
    abstract fun clearError()
}

/**
 * Base interface for UI state
 */
interface BaseUiState {
    val isLoading: Boolean
    val error: String?
}
