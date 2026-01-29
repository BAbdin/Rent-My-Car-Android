package rentmycar.app.presentation.cars

import android.net.Uri
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import rentmycar.app.core.network.NetworkResult
import rentmycar.app.core.storage.UserManager
import rentmycar.app.domain.model.Car
import rentmycar.app.domain.model.CarPhoto
import rentmycar.app.domain.model.CarTransmission
import rentmycar.app.domain.usecase.CreateCarUseCase
import rentmycar.app.domain.usecase.DeleteCarPhotoUseCase
import rentmycar.app.domain.usecase.GetCarByIdUseCase
import rentmycar.app.domain.usecase.GetCarPhotosUseCase
import rentmycar.app.domain.usecase.UpdateCarUseCase
import rentmycar.app.domain.usecase.UploadCarPhotosUseCase
import rentmycar.app.presentation.common.BaseUiState
import rentmycar.app.presentation.common.BaseViewModel
import java.io.File

// ViewModel for car form screen
class CarFormViewModel(
    // For creating a car
    private val createCarUseCase: CreateCarUseCase,
    // For updating a car
    private val updateCarUseCase: UpdateCarUseCase,
    // For getting car by ID
    private val getCarByIdUseCase: GetCarByIdUseCase,
    // For getting user info
    private val userManager: UserManager,
    // For uploading photos
    private val uploadCarPhotosUseCase: UploadCarPhotosUseCase,
    // For getting existing photos
    private val getCarPhotosUseCase: GetCarPhotosUseCase,
    // For deleting photos
    private val deleteCarPhotoUseCase: DeleteCarPhotoUseCase
) : BaseViewModel<CarFormUiState>() {


    //ui state can you easy save the information and edite
    // Keeps all data and state for the car screen
    override val _uiState = MutableStateFlow(CarFormUiState())
    // Save user ID here
    private var currentUserId: Int? = null
    // When ViewModel starts, get user
    init {
        loadCurrentUser()
    }

    // Get current user
    private fun loadCurrentUser() {
        viewModelScope.launch {
            // Ask userManager for user ID
            currentUserId = userManager.getUser()?.id
        }
    }

    // Start again with empty screen (for new car)
    fun resetState() {
        // Make everything empty
        _uiState.value = CarFormUiState()
        // Get the user
        loadCurrentUser()
    }

    // Load car info by car ID
    fun loadCar(carId: Int) {
        viewModelScope.launch {
            // Show loading spinner, clear error
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            // // Try to get car info from the server
            when (val result = getCarByIdUseCase(carId)) {
                // If getting car is successful
                is NetworkResult.Success -> {
                    // Get the car data
                    val car = result.data
                    // Update the screen with car info
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isEditMode = true,
                        carId = car.id,
                        licensePlate = car.licensePlate,
                        brand = car.brand,
                        type = car.type,
                        model = car.model,
                        transmission = car.transmission,
                        latitude = car.latitude.toString(),
                        longitude = car.longitude.toString(),
                        pricePerHour = car.pricePerHour.toString()
                    )
                    // Load existing photos for this car
                    loadExistingPhotos(carId)
                }
                // If there is an error
                is NetworkResult.Error -> {
                    // Show error message
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
                // If still loading, do nothing
                is NetworkResult.Loading -> {
                    // Do nothing if still loading
                }
            }
        }
    }
    
    // Load existing photos for a car
    private fun loadExistingPhotos(carId: Int) {
        viewModelScope.launch {
            when (val result = getCarPhotosUseCase(carId)) {
                is NetworkResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        existingPhotos = result.data
                    )
                }
                is NetworkResult.Error -> {
                    // Don't show error for photos, just log it
                    println("DEBUG: Failed to load photos: ${result.message}")
                }
                is NetworkResult.Loading -> {}
            }
        }
    }
    fun updateField(field: CarFormField, value: String) {
        // look watch one do you want to change
        _uiState.value = when (field) {
            CarFormField.LICENSE_PLATE -> _uiState.value.copy(licensePlate = value)
            CarFormField.BRAND -> _uiState.value.copy(brand = value)
            CarFormField.TYPE -> _uiState.value.copy(type = value)
            CarFormField.MODEL -> _uiState.value.copy(model = value)
            CarFormField.LATITUDE -> _uiState.value.copy(latitude = value)
            CarFormField.LONGITUDE -> _uiState.value.copy(longitude = value)
            CarFormField.PRICE_PER_HOUR -> _uiState.value.copy(pricePerHour = value)
        }
    }

    fun updateTransmission(transmission: CarTransmission) {
        // Update the transmission value
        _uiState.value = _uiState.value.copy(transmission = transmission)
    }

    // Function to save or change a car
    fun saveCar() {
        // Get the current car info
        val state = _uiState.value

        // Check if the form is filled
        if (!validateForm()) return
        // Change location and price to numbers
        val latitude = state.latitude.toDoubleOrNull() ?: 0.0
        val longitude = state.longitude.toDoubleOrNull() ?: 0.0
        val pricePerHour = state.pricePerHour.toDoubleOrNull() ?: 0.0
        // Start saving
        viewModelScope.launch {
            // Tell the app we are saving,
            _uiState.value = _uiState.value.copy(isSaving = true, error = null)
            // Check if we are changing a car or making a new one
            val result = if (state.isEditMode && state.carId != null) {
                // Update an existing car
                updateCarUseCase(
                    id = state.carId,
                    licensePlate = state.licensePlate,
                    brand = state.brand,
                    type = state.type,
                    model = state.model,
                    transmission = state.transmission.name,
                    latitude = latitude,
                    longitude = longitude,
                    pricePerHour = pricePerHour
                )
            } else {
                // get user id
                val ownerId = currentUserId
                // Print for debugging
                println("DEBUG CarFormViewModel: Creating car with ownerId=$ownerId")
                //if there is no  user show error
                if (ownerId == null) {
                    _uiState.value = _uiState.value.copy(isSaving = false, error = "User not loaded")
                    return@launch
                }
                createCarUseCase(
                    licensePlate = state.licensePlate,
                    brand = state.brand,
                    type = state.type,
                    model = state.model,
                    transmission = state.transmission.name,
                    latitude = latitude,
                    longitude = longitude,
                    pricePerHour = pricePerHour,
                    ownerId = ownerId
                )
            }
            // Check what happened after saving
            when (result) {
                //if the save is okay
                is NetworkResult.Success -> {
                    // Get the car ID (either existing or new)
                    val carIdToUse = if (state.isEditMode) state.carId else (result.data as? Int)
                    
                    // If we have pending photos, upload them
                    if (_uiState.value.pendingPhotos.isNotEmpty() && carIdToUse != null) {
                        uploadPendingPhotos(carIdToUse)
                    }
                    // Stop saving and show that it worked
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        saveSuccess = true
                    )
                }
                // if its not okay
                is NetworkResult.Error -> {
                    // Stop saving and show the error message
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        error = result.message
                    )
                }
                // If still saving, do nothing

                is NetworkResult.Loading -> {}
            }
        }
    }

    //function to check if the form is filled in correctly
    private fun validateForm(): Boolean {
        // Get the current form data
        val state = _uiState.value
        // Make an empty list for error messages
        val errors = mutableMapOf<CarFormField, String>()
        // Check if license plate is filled in, else show error
        if (state.licensePlate.isBlank()) {
            errors[CarFormField.LICENSE_PLATE] = "Kenteken is verplicht"
        }
        if (state.brand.isBlank()) {
            errors[CarFormField.BRAND] = "Merk is verplicht"
        }
        if (state.type.isBlank()) {
            errors[CarFormField.TYPE] = "Type is verplicht"
        }
        if (state.model.isBlank()) {
            errors[CarFormField.MODEL] = "Model is verplicht"
        }
        if (state.latitude.toDoubleOrNull() == null) {
            errors[CarFormField.LATITUDE] = "Ongeldige breedtegraad"
        }
        if (state.longitude.toDoubleOrNull() == null) {
            errors[CarFormField.LONGITUDE] = "Ongeldige lengtegraad"
        }
        if (state.pricePerHour.toDoubleOrNull() == null || state.pricePerHour.toDouble() <= 0) {
            errors[CarFormField.PRICE_PER_HOUR] = "Ongeldige prijs"
        }
        // Put the error messages in the app state
        _uiState.value = _uiState.value.copy(fieldErrors = errors)
        // Return true if there are no errors, else false
        return errors.isEmpty()

    }
    // Set saveSuccess to false so you can save again
    fun resetSaveSuccess() {
        _uiState.value = _uiState.value.copy(saveSuccess = false)
    }
    // Remove error from the screen
    override fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
    
    // ===== Photo Functions =====
    
    /**
     * Add a photo to the list (from camera or gallery)
     * @param uri The URI of the photo
     * @param file The file object for uploading
     */
    fun addPhoto(uri: Uri, file: File) {
        val currentPhotos = _uiState.value.pendingPhotos.toMutableList()
        currentPhotos.add(PendingPhoto(uri = uri, file = file))
        _uiState.value = _uiState.value.copy(pendingPhotos = currentPhotos)
    }
    
    /**
     * Remove a photo from the pending list
     * @param index The index of the photo to remove
     */
    fun removePhoto(index: Int) {
        val currentPhotos = _uiState.value.pendingPhotos.toMutableList()
        if (index in currentPhotos.indices) {
            currentPhotos.removeAt(index)
            _uiState.value = _uiState.value.copy(pendingPhotos = currentPhotos)
        }
    }
    
    /**
     * Upload pending photos after car is created
     * @param carId The ID of the car to upload photos for
     */
    private suspend fun uploadPendingPhotos(carId: Int) {
        val photos = _uiState.value.pendingPhotos
        if (photos.isEmpty()) return
        
        _uiState.value = _uiState.value.copy(isUploadingPhotos = true)
        
        val files = photos.map { it.file }
        when (val result = uploadCarPhotosUseCase(carId, files)) {
            is NetworkResult.Success -> {
                // Photos uploaded successfully - add to existing photos
                val newPhotos = result.data
                _uiState.value = _uiState.value.copy(
                    isUploadingPhotos = false,
                    pendingPhotos = emptyList(),
                    existingPhotos = _uiState.value.existingPhotos + newPhotos
                )
            }
            is NetworkResult.Error -> {
                // Photo upload failed, but car was created
                _uiState.value = _uiState.value.copy(
                    isUploadingPhotos = false,
                    error = "Auto opgeslagen, maar foto's uploaden mislukt: ${result.message}"
                )
            }
            is NetworkResult.Loading -> {}
        }
    }
    
    /**
     * Delete an existing photo from the server
     * @param photo The photo to delete
     */
    fun deleteExistingPhoto(photo: CarPhoto) {
        val carId = _uiState.value.carId ?: return
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isUploadingPhotos = true)
            
            when (val result = deleteCarPhotoUseCase(carId, photo.id)) {
                is NetworkResult.Success -> {
                    // Remove from existing photos list
                    val updatedPhotos = _uiState.value.existingPhotos.filter { it.id != photo.id }
                    _uiState.value = _uiState.value.copy(
                        isUploadingPhotos = false,
                        existingPhotos = updatedPhotos
                    )
                }
                is NetworkResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isUploadingPhotos = false,
                        error = "Foto verwijderen mislukt: ${result.message}"
                    )
                }
                is NetworkResult.Loading -> {}
            }
        }
    }
}

// this is a list that you have to fields for the car
enum class CarFormField {
    LICENSE_PLATE,
    BRAND,
    TYPE,
    MODEL,
    LATITUDE,
    LONGITUDE,
    PRICE_PER_HOUR
}


// This class keeps all info for the car form and saving the car
data class CarFormUiState(
    // Is the screen loading?
    override val isLoading: Boolean = false,
    // Is the app saving the car?
    val isSaving: Boolean = false,
    // Did saving work?
    val saveSuccess: Boolean = false,
    val isEditMode: Boolean = false,
    val carId: Int? = null,
    val licensePlate: String = "",
    val brand: String = "",
    val type: String = "",
    val model: String = "",
    val transmission: CarTransmission = CarTransmission.MANUAL,
    val latitude: String = "",
    val longitude: String = "",
    val pricePerHour: String = "",
    val fieldErrors: Map<CarFormField, String> = emptyMap(),
    override val error: String? = null,
    // Photo fields
    val pendingPhotos: List<PendingPhoto> = emptyList(),
    val existingPhotos: List<CarPhoto> = emptyList(),
    val isUploadingPhotos: Boolean = false
) : BaseUiState

/**
 * Represents a photo that is pending upload
 */
data class PendingPhoto(
    val uri: Uri,
    val file: File
)
