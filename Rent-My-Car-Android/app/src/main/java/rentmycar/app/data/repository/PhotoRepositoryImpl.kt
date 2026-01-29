package rentmycar.app.data.repository

import rentmycar.app.core.network.ErrorHandler
import rentmycar.app.core.network.NetworkResult
import rentmycar.app.data.api.PhotoApi
import rentmycar.app.data.mapper.PhotoMapper
import rentmycar.app.domain.model.CarPhoto
import rentmycar.app.domain.repository.PhotoRepository
import java.io.File

/**
 * Implementation of PhotoRepository
 * Handles photo operations via the API
 */
class PhotoRepositoryImpl(
    private val photoApi: PhotoApi,
    private val photoMapper: PhotoMapper,
    private val errorHandler: ErrorHandler
) : PhotoRepository {

    override suspend fun uploadPhotos(carId: Int, photos: List<File>): NetworkResult<List<CarPhoto>> {
        return errorHandler.handleRequest {
            val response = photoApi.uploadPhotos(carId, photos)
            photoMapper.toDomainList(response)
        }
    }

    override suspend fun getPhotosForCar(carId: Int): NetworkResult<List<CarPhoto>> {
        return errorHandler.handleRequest {
            val response = photoApi.getPhotosForCar(carId)
            photoMapper.toDomainList(response)
        }
    }

    override suspend fun deletePhoto(carId: Int, photoId: Int): NetworkResult<Unit> {
        return errorHandler.handleRequest {
            photoApi.deletePhoto(carId, photoId)
        }
    }
}
