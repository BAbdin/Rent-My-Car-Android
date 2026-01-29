package rentmycar.app.data.repository

import rentmycar.app.core.network.ErrorHandler
import rentmycar.app.core.network.NetworkResult
import rentmycar.app.data.api.CarApi
import rentmycar.app.data.dto.CreateCarRequest
import rentmycar.app.data.dto.UpdateCarRequest
import rentmycar.app.data.mapper.CarMapper
import rentmycar.app.domain.model.Car
import rentmycar.app.domain.repository.CarRepository

class CarRepositoryImpl(
    private val carApi: CarApi,
    private val carMapper: CarMapper,
    private val errorHandler: ErrorHandler
) : CarRepository {

    override suspend fun getAllCars(): NetworkResult<List<Car>> {
        return errorHandler.handleRequest {
            val response = carApi.getAllCars()
            carMapper.toDomainList(response)
        }
    }

    override suspend fun getCarById(id: Int): NetworkResult<Car> {
        return errorHandler.handleRequest {
            val response = carApi.getCarById(id)
            carMapper.toDomain(response)
        }
    }

    override suspend fun createCar(
        licensePlate: String,
        brand: String,
        type: String,
        model: String,
        transmission: String,
        latitude: Double,
        longitude: Double,
        pricePerHour: Double,
        ownerId: Int
    ): NetworkResult<Int> {
        return errorHandler.handleRequest {
            val request = CreateCarRequest(
                licensePlate = licensePlate,
                brand = brand,
                type = type,
                model = model,
                transmission = transmission,
                latitude = latitude,
                longitude = longitude,
                pricePerHour = pricePerHour,
                ownerId = ownerId
            )
            val response = carApi.createCar(request)
            response.id
        }
    }

    override suspend fun updateCar(
        id: Int,
        licensePlate: String,
        brand: String,
        type: String,
        model: String,
        transmission: String,
        latitude: Double,
        longitude: Double,
        pricePerHour: Double
    ): NetworkResult<Unit> {
        return errorHandler.handleRequest {
            val request = UpdateCarRequest(
                licensePlate = licensePlate,
                brand = brand,
                type = type,
                model = model,
                transmission = transmission,
                latitude = latitude,
                longitude = longitude,
                pricePerHour = pricePerHour
            )
            carApi.updateCar(id, request)
        }
    }

    override suspend fun deleteCar(id: Int): NetworkResult<Unit> {
        return errorHandler.handleRequest {
            carApi.deleteCar(id)
        }
    }
}
