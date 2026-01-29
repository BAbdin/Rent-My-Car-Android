package rentmycar.app.data.dto

import kotlinx.serialization.Serializable

/**
 * Response from the server when getting photo info
 */
@Serializable
data class PhotoDto(
    val id: Int,
    val carId: Int,
    val filename: String,
    val url: String,
    val uploadedAt: String
)
