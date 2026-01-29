package rentmycar.app.data.mapper

import rentmycar.app.data.dto.CarDto
import rentmycar.app.domain.model.Car
import rentmycar.app.domain.model.CarTransmission

class CarMapper {
    fun toDomain(dto: CarDto): Car = Car(
        id = dto.id,
        licensePlate = dto.licensePlate,
        brand = dto.brand,
        type = dto.type,
        model = dto.model,
        transmission = CarTransmission.fromString(dto.transmission),
        latitude = dto.location.latitude,
        longitude = dto.location.longitude,
        pricePerHour = dto.pricePerHour,
        ownerId = dto.ownerId
    )

    fun toDomainList(dtos: List<CarDto>): List<Car> = dtos.map { toDomain(it) }
}
