package rentmycar.app.domain.model

data class Car(
    val id: Int,
    val licensePlate: String,
    val brand: String,
    val type: String,
    val model: String,
    val transmission: CarTransmission,
    val latitude: Double,
    val longitude: Double,
    val pricePerHour: Double,
    val ownerId: Int
) {
    val displayName: String
        get() = "$brand $model"

    val formattedPrice: String
        get() = "€%.2f/uur".format(pricePerHour)
}

enum class CarTransmission {
    AUTOMATIC,
    MANUAL;

    val displayName: String
        get() = when (this) {
            AUTOMATIC -> "Automaat"
            MANUAL -> "Handgeschakeld"
        }

    companion object {
        fun fromString(value: String): CarTransmission {
            return when (value.uppercase()) {
                "AUTOMATIC" -> AUTOMATIC
                "MANUAL" -> MANUAL
                else -> MANUAL
            }
        }
    }
}
