package rentmycar.app.domain.usecase

import rentmycar.app.core.network.NetworkResult
import rentmycar.app.domain.model.CarPhoto
import rentmycar.app.domain.repository.PhotoRepository

/**
 * Use case for getting car photos
 */
class GetCarPhotosUseCase(
    private val photoRepository: PhotoRepository
) {
    /**
     * Get all photos for a car
     * 
     * @param carId The car ID to get photos for
     * @return Result containing list of photos
     */
    suspend operator fun invoke(carId: Int): NetworkResult<List<CarPhoto>> {
        return photoRepository.getPhotosForCar(carId)
    }
}
