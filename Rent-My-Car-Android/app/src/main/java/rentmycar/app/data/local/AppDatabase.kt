package rentmycar.app.data.local

import rentmycar.app.data.local.entities.PlaceholderEntity
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import kotlin.time.Instant

/**
 * Room database for local data storage and offline caching
 * Uses kotlinx-datetime (KMP ready) instead of java.util.Date
 *
 * TODO: Add all entity classes in the entities array once created
 * TODO: Create DAO interfaces for each entity
 * TODO: Update version number when schema changes
 * TODO: Provide migration paths for schema changes
 */
@Database(
    entities = [
        PlaceholderEntity::class,  // Temporary placeholder - replace with real entities
        // TODO: Add entity classes here as you create them
        // UserEntity::class,
        // CarEntity::class,
        // LocationEntity::class,
        // ReservationEntity::class,
        // TripLogEntity::class,
        // AdvertisementEntity::class,
    ],
    version = 1,
    exportSchema = false //fow now we are not exporting the schema
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    // TODO: Add abstract DAO methods here as you create entity DAOs
    // Example:
    // abstract fun userDao(): UserDao
    // abstract fun carDao(): CarDao
    // abstract fun locationDao(): LocationDao
    // abstract fun reservationDao(): ReservationDao
    // abstract fun tripLogDao(): TripLogDao
    // abstract fun advertisementDao(): AdvertisementDao

    companion object {
        const val DATABASE_NAME = "rent_my_car_database"
    }
}

/**
 * Type converters for Room database
 * Converts complex types to and from database-compatible types
 */
class Converters {

    /**
     * Convert timestamp (milliseconds) to Instant
     */
    @TypeConverter
    fun fromTimestamp(value: Long?): Instant? {
        return value?.let { Instant.fromEpochMilliseconds(it) }
    }

    /**
     * Convert Instant to timestamp (milliseconds)
     */
    @TypeConverter
    fun instantToTimestamp(instant: Instant?): Long? {
        return instant?.toEpochMilliseconds()
    }

    /**
     * Convert comma-separated string to List<String>
     */
    @TypeConverter
    fun fromStringList(value: String?): List<String>? {
        return value?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }
    }

    /**
     * Convert List<String> to comma-separated string
     */
    @TypeConverter
    fun stringListToString(list: List<String>?): String? {
        return list?.joinToString(",")
    }

    // TODO: Add more converters as needed for your entities
}
