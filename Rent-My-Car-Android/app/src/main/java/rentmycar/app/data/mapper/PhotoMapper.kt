package rentmycar.app.data.mapper

import rentmycar.app.data.dto.PhotoDto
import rentmycar.app.domain.model.CarPhoto

/**
 * Mapper for converting between PhotoDto and CarPhoto domain model
 */
class PhotoMapper {

    /**
     * Convert PhotoDto to CarPhoto domain model
     */
    fun toDomain(dto: PhotoDto): CarPhoto {
        return CarPhoto(
            id = dto.id,
            carId = dto.carId,
            filename = dto.filename,
            url = dto.url,
            uploadedAt = dto.uploadedAt
        )
    }

    /**
     * Convert list of PhotoDto to list of CarPhoto
     */
    fun toDomainList(dtos: List<PhotoDto>): List<CarPhoto> {
        return dtos.map { toDomain(it) }
    }
}
