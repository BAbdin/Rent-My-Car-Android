package rentmycar.app.domain.usecase

import rentmycar.app.core.network.NetworkResult
import rentmycar.app.domain.repository.PhotoRepository

/**
 * Use case for deleting a car photo
 */
class DeleteCarPhotoUseCase(
    private val photoRepository: PhotoRepository
) {
    /**
     * Delete a photo from a car
     * 
     * @param carId The car ID
     * @param photoId The photo ID to delete
     * @return Result indicating success or failure
     */
    suspend operator fun invoke(carId: Int, photoId: Int): NetworkResult<Unit> {
        return photoRepository.deletePhoto(carId, photoId)
    }
}
