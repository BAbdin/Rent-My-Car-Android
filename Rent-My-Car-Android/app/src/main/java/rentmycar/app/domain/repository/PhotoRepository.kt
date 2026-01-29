package rentmycar.app.domain.repository

import rentmycar.app.core.network.NetworkResult
import rentmycar.app.domain.model.CarPhoto
import java.io.File

/**
 * Repository interface for photo operations
 */
interface PhotoRepository {
    
    /**
     * Upload photos for a car
     * 
     * @param carId The car ID to upload photos for
     * @param photos List of photo files
     * @return Result containing list of uploaded photos
     */
    suspend fun uploadPhotos(carId: Int, photos: List<File>): NetworkResult<List<CarPhoto>>
    
    /**
     * Get all photos for a car
     * 
     * @param carId The car ID
     * @return Result containing list of photos
     */
    suspend fun getPhotosForCar(carId: Int): NetworkResult<List<CarPhoto>>
    
    /**
     * Delete a photo
     * 
     * @param carId The car ID
     * @param photoId The photo ID to delete
     * @return Result indicating success or failure
     */
    suspend fun deletePhoto(carId: Int, photoId: Int): NetworkResult<Unit>
}
