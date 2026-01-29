package rentmycar.app.presentation.cars

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import rentmycar.app.core.network.NetworkResult
import rentmycar.app.core.storage.UserManager
import rentmycar.app.domain.model.Car
import rentmycar.app.domain.model.CarPhoto
import rentmycar.app.domain.usecase.DeleteCarUseCase
import rentmycar.app.domain.usecase.GetAllCarsUseCase
import rentmycar.app.domain.usecase.GetCarPhotosUseCase
import rentmycar.app.presentation.common.BaseUiState
import rentmycar.app.presentation.common.BaseViewModel

// This class controls the car list screen
class CarsViewModel(
    // Use case to get all cars from the server
    private val getAllCarsUseCase: GetAllCarsUseCase,
    // Use case to delete a car
    private val deleteCarUseCase: DeleteCarUseCase,
    // Manages user info (who is logged in)
    private val userManager: UserManager,
    // Use case to get photos for a car
    private val getCarPhotosUseCase: GetCarPhotosUseCase
) : BaseViewModel<CarsUiState>() {

    //This keeps all the info for the car screen,like the car list, errors, and loading state
    override val _uiState = MutableStateFlow(CarsUiState())

    //saves the current user id
    private var currentUserId: Int? = null
    // run when the class is created(car)
    init {
        //load the user info and car list
        loadCurrentUserAndCars()
    }

    // This function loads the user info and the car list
    private fun loadCurrentUserAndCars() {
        viewModelScope.launch {
            // Get the user info (who is logged in)
            val user = userManager.getUser()
            currentUserId = user?.id
            println("DEBUG CarsViewModel: currentUserId = $currentUserId")
            _uiState.value = _uiState.value.copy(currentUserId = currentUserId)
            loadCarsInternal()
        }
    }

    private suspend fun loadCarsInternal() {
        _uiState.value = _uiState.value.copy(isLoading = true, error = null)

        when (val result = getAllCarsUseCase()) {
            is NetworkResult.Success -> {
                result.data.forEach { car ->
                    println("DEBUG CarsViewModel: car.id=${car.id}, car.ownerId=${car.ownerId}, currentUserId=$currentUserId, isOwner=${car.ownerId == currentUserId}")
                }
                _uiState.value = _uiState.value.copy(
                    cars = result.data,
                    isLoading = false
                )
                // Load photos for each car
                loadPhotosForCars(result.data)
            }
            is NetworkResult.Error -> {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = result.message
                )
            }
            is NetworkResult.Loading -> {}
        }
    }
    
    // Load the first photo for each car
    private fun loadPhotosForCars(cars: List<Car>) {
        cars.forEach { car ->
            viewModelScope.launch {
                when (val result = getCarPhotosUseCase(car.id)) {
                    is NetworkResult.Success -> {
                        val firstPhoto = result.data.firstOrNull()
                        if (firstPhoto != null) {
                            val currentPhotos = _uiState.value.carPhotos.toMutableMap()
                            currentPhotos[car.id] = firstPhoto
                            _uiState.value = _uiState.value.copy(carPhotos = currentPhotos)
                        }
                    }
                    is NetworkResult.Error -> {
                        // Ignore photo loading errors
                    }
                    is NetworkResult.Loading -> {}
                }
            }
        }
    }

    fun loadCars() {
        viewModelScope.launch {
            loadCarsInternal()
        }
    }

    /**
     * Refresh both user data and cars list
     * Call this when returning to the screen
     */
    fun refresh() {
        loadCurrentUserAndCars()
    }

    fun deleteCar(carId: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isDeleting = true, error = null)

            when (val result = deleteCarUseCase(carId)) {
                is NetworkResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isDeleting = false,
                        deleteSuccess = true
                    )
                    loadCars()
                }
                is NetworkResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isDeleting = false,
                        error = result.message
                    )
                }
                is NetworkResult.Loading -> {}
            }
        }
    }

    fun resetDeleteSuccess() {
        _uiState.value = _uiState.value.copy(deleteSuccess = false)
    }

    override fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}

data class CarsUiState(
    val cars: List<Car> = emptyList(),
    val carPhotos: Map<Int, CarPhoto> = emptyMap(),
    val currentUserId: Int? = null,
    override val isLoading: Boolean = true,
    val isDeleting: Boolean = false,
    val deleteSuccess: Boolean = false,
    override val error: String? = null
) : BaseUiState
