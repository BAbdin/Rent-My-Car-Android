package rentmycar.app.domain.usecase

import rentmycar.app.core.network.NetworkResult
import rentmycar.app.domain.repository.CarRepository

class CreateCarUseCase(
    // This repository works with car data
    private val carRepository: CarRepository
) {
    suspend operator fun invoke(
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
        // Send all data to repository
        return carRepository.createCar(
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
    }
}
