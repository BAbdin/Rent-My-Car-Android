package rentmycar.app.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Placeholder entity to satisfy Room Database requirements
 * TODO: Remove this once you have real entities
 */
@Entity(tableName = "placeholder")
data class PlaceholderEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0
)
