package rentmycar.app.domain.usecase

import rentmycar.app.core.network.NetworkResult
import rentmycar.app.domain.repository.CarRepository

class UpdateCarUseCase(
    private val carRepository: CarRepository
) {
    suspend operator fun invoke(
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
        return carRepository.updateCar(
            id = id,
            licensePlate = licensePlate,
            brand = brand,
            type = type,
            model = model,
            transmission = transmission,
            latitude = latitude,
            longitude = longitude,
            pricePerHour = pricePerHour
        )
    }
}
