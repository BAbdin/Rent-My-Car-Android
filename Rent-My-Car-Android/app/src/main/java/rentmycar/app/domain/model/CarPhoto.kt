package rentmycar.app.domain.model

/**
 * Domain model for a car photo
 */
data class CarPhoto(
    val id: Int,
    val carId: Int,
    val filename: String,
    val url: String,
    val uploadedAt: String
)
