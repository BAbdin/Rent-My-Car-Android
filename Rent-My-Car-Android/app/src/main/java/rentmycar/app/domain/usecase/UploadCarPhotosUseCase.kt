package rentmycar.app.domain.usecase

import rentmycar.app.core.network.NetworkResult
import rentmycar.app.domain.model.CarPhoto
import rentmycar.app.domain.repository.PhotoRepository
import java.io.File

/**
 * Use case for uploading car photos
 * Takes care of uploading photos for a specific car
 */
class UploadCarPhotosUseCase(
    private val photoRepository: PhotoRepository
) {
    /**
     * Upload photos for a car
     * 
     * @param carId The car ID to upload photos for
     * @param photos List of photo files to upload
     * @return Result containing uploaded photos info
     */
    suspend operator fun invoke(carId: Int, photos: List<File>): NetworkResult<List<CarPhoto>> {
        // Check if there are photos to upload
        if (photos.isEmpty()) {
            return NetworkResult.Error("Geen foto's geselecteerd")
        }
        
        // Upload photos via repository
        return photoRepository.uploadPhotos(carId, photos)
    }
}
