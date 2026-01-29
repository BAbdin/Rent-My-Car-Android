package rentmycar.app.domain.usecase

import rentmycar.app.core.network.NetworkResult
import rentmycar.app.domain.model.Car
import rentmycar.app.domain.repository.CarRepository

class GetAllCarsUseCase(
    private val carRepository: CarRepository
) {
    suspend operator fun invoke(): NetworkResult<List<Car>> {
        return carRepository.getAllCars()
    }
}
