package rentmycar.app.data.api

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import rentmycar.app.data.dto.CarDto
import rentmycar.app.data.dto.CreateCarRequest
import rentmycar.app.data.dto.CreateCarResponse
import rentmycar.app.data.dto.UpdateCarRequest

class CarApi(
    // Used to send requests
    private val client: HttpClient,
    // The main address of the server
    private val baseUrl: String
) {

    /**
     * Get all cars
     * This function asks the server for all cars
     * The server sends a list of cars back
     */
    suspend fun getAllCars(): List<CarDto> {
        return client.get("$baseUrl/cars").body()
    }

    suspend fun getCarById(id: Int): CarDto {
        return client.get("$baseUrl/cars/$id").body()
    }
    /**
     * Create a new car
     * This function sends new car data to the server
     * The server sends the created car back
     */
    suspend fun createCar(request: CreateCarRequest): CreateCarResponse {
        //post request
        return client.post("$baseUrl/cars") {
            //tell server we are bussy with sending
            contentType(ContentType.Application.Json)
            // Add the car data to the request
            setBody(request)
        }.body()
    }

/**  This function sends updated car data to the server for a specific car ID.
    The server updates the car and returns no data.  */
    suspend fun updateCar(id: Int, request: UpdateCarRequest) {
        val response = client.put("$baseUrl/cars/$id") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }
        if (!response.status.isSuccess()) {
            throw io.ktor.client.plugins.ResponseException(response, response.bodyAsText())
        }
    }
    /**
     *delet a car
     * This function updates car data by ID
     * The server sends no data back
     */
    suspend fun deleteCar(id: Int) {
        val response = client.delete("$baseUrl/cars/$id")
        if (!response.status.isSuccess()) {
            throw io.ktor.client.plugins.ResponseException(response, response.bodyAsText())
        }
    }
}
