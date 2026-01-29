package rentmycar.app.domain.repository

import rentmycar.app.core.network.NetworkResult
import rentmycar.app.domain.model.Car

interface CarRepository {
    suspend fun getAllCars(): NetworkResult<List<Car>>
    suspend fun getCarById(id: Int): NetworkResult<Car>
    suspend fun createCar(
        licensePlate: String,
        brand: String,
        type: String,
        model: String,
        transmission: String,
        latitude: Double,
        longitude: Double,
        pricePerHour: Double,
        ownerId: Int
    ): NetworkResult<Int>
    suspend fun updateCar(
        id: Int,
        licensePlate: String,
        brand: String,
        type: String,
        model: String,
        transmission: String,
        latitude: Double,
        longitude: Double,
        pricePerHour: Double
    ): NetworkResult<Unit>
    suspend fun deleteCar(id: Int): NetworkResult<Unit>
}
