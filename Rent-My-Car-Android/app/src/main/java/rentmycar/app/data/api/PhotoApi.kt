package rentmycar.app.data.api

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.client.request.forms.*
import io.ktor.http.*
import rentmycar.app.data.dto.PhotoDto
import java.io.File

/**
 * API for car photo operations
 * Handles photo upload and retrieval from the backend
 */
class PhotoApi(
    private val client: HttpClient,
    private val baseUrl: String
) {

    /**
     * Upload photos for a car
     * Uses multipart form data to send image files
     * 
     * @param carId The ID of the car to upload photos for
     * @param photos List of photo files to upload
     * @return List of uploaded photo info from server
     */
    suspend fun uploadPhotos(carId: Int, photos: List<File>): List<PhotoDto> {
        return client.submitFormWithBinaryData(
            url = "$baseUrl/cars/$carId/photos",
            formData = formData {
                photos.forEach { file ->
                    append(
                        key = "photos",
                        value = file.readBytes(),
                        headers = Headers.build {
                            append(HttpHeaders.ContentType, getContentType(file))
                            append(HttpHeaders.ContentDisposition, "filename=\"${file.name}\"")
                        }
                    )
                }
            }
        ) {
            // Set content type for multipart
            contentType(ContentType.MultiPart.FormData)
        }.body()
    }

    /**
     * Get all photos for a car
     * 
     * @param carId The ID of the car
     * @return List of photo info
     */
    suspend fun getPhotosForCar(carId: Int): List<PhotoDto> {
        return client.get("$baseUrl/cars/$carId/photos").body()
    }

    /**
     * Delete a photo
     * 
     * @param carId The car ID
     * @param photoId The photo ID to delete
     */
    suspend fun deletePhoto(carId: Int, photoId: Int) {
        client.delete("$baseUrl/cars/$carId/photos/$photoId")
    }

    /**
     * Get content type based on file extension
     */
    private fun getContentType(file: File): String {
        return when (file.extension.lowercase()) {
            "jpg", "jpeg" -> "image/jpeg"
            "png" -> "image/png"
            "gif" -> "image/gif"
            "webp" -> "image/webp"
            else -> "application/octet-stream"
        }
    }
}
