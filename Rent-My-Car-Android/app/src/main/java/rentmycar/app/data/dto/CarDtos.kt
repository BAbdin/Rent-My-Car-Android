package rentmycar.app.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class CarDto(
    val id: Int,
    val licensePlate: String,
    val brand: String,
    val type: String,
    val model: String,
    val transmission: String,
    val location: LatLongDto,
    val pricePerHour: Double,
    val ownerId: Int
)

@Serializable
data class LatLongDto(
    val latitude: Double,
    val longitude: Double
)

@Serializable
data class CreateCarRequest(
    val licensePlate: String,
    val brand: String,
    val type: String,
    val model: String,
    val transmission: String,
    val latitude: Double,
    val longitude: Double,
    val pricePerHour: Double,
    val ownerId: Int
)

@Serializable
data class UpdateCarRequest(
    val licensePlate: String,
    val brand: String,
    val type: String,
    val model: String,
    val transmission: String,
    val latitude: Double,
    val longitude: Double,
    val pricePerHour: Double
)

@Serializable
data class CreateCarResponse(
    val id: Int
)
