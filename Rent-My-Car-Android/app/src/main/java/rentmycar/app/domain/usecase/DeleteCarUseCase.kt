package rentmycar.app.domain.usecase

import rentmycar.app.core.network.NetworkResult
import rentmycar.app.domain.repository.CarRepository

class DeleteCarUseCase(
    private val carRepository: CarRepository
) {
    suspend operator fun invoke(id: Int): NetworkResult<Unit> {
        return carRepository.deleteCar(id)
    }
}
