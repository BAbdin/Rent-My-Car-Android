package rentmycar.app.domain.usecase

import rentmycar.app.core.network.NetworkResult
import rentmycar.app.domain.model.Car
import rentmycar.app.domain.repository.CarRepository

class GetCarByIdUseCase(
    private val carRepository: CarRepository
) {
    suspend operator fun invoke(id: Int): NetworkResult<Car> {
        return carRepository.getCarById(id)
    }
}
