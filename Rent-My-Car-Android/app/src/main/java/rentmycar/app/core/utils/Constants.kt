package rentmycar.app.core.utils

/**
 * App-wide constants
 */
object Constants {

    // API Configuration
    const val BASE_URL = "http://10.0.2.2:8080/"
    const val API_TIMEOUT = 30L // seconds

    // Pagination
    const val DEFAULT_PAGE_SIZE = 20
    const val INITIAL_PAGE = 1

    // Date/Time Formats
    const val DATE_FORMAT = "yyyy-MM-dd"
    const val TIME_FORMAT = "HH:mm"
    const val DATETIME_FORMAT = "yyyy-MM-dd'T'HH:mm:ss"

    // Validation
    const val MIN_PASSWORD_LENGTH = 8
    const val MAX_PASSWORD_LENGTH = 50
    const val MIN_NAME_LENGTH = 2
    const val MAX_NAME_LENGTH = 100

    // File Upload
    const val MAX_IMAGE_SIZE_MB = 5
    const val MAX_IMAGES_PER_CAR = 10

    // Cache
    const val CACHE_VALIDITY_HOURS = 24

    // Map
    const val DEFAULT_ZOOM = 15f
    const val DEFAULT_LATITUDE = 51.5074 // London
    const val DEFAULT_LONGITUDE = -0.1278

    // Theme
    const val THEME_LIGHT = "light"
    const val THEME_DARK = "dark"
    const val THEME_SYSTEM = "system"
}
