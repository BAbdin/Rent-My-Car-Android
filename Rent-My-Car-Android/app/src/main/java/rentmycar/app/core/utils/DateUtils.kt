
package rentmycar.app.core.utils

import kotlin.time.Clock
import kotlinx.datetime.*
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

/**
 * Utility object for date and time operations
 * Uses kotlinx-datetime (KMP ready) instead of java.time
 */
object DateUtils {

    /**
     * Format Instant to date string (yyyy-MM-dd)
     */
    fun formatDate(instant: Instant): String {
        val localDateTime = instant.toLocalDateTime(TimeZone.currentSystemDefault())
        return "${localDateTime.year}-${localDateTime.month.number.toString().padStart(2, '0')}-${localDateTime.day.toString().padStart(2, '0')}"
    }

    /**
     * Format Instant to time string (HH:mm)
     */
    fun formatTime(instant: Instant): String {
        val localDateTime = instant.toLocalDateTime(TimeZone.currentSystemDefault())
        return "${localDateTime.hour.toString().padStart(2, '0')}:${localDateTime.minute.toString().padStart(2, '0')}"
    }

    /**
     * Format Instant to datetime string (yyyy-MM-dd HH:mm)
     */
    fun formatDateTime(instant: Instant): String {
        return "${formatDate(instant)} ${formatTime(instant)}"
    }

    /**
     * Parse date string (yyyy-MM-dd) to Instant
     */
    fun parseDate(dateString: String): Instant {
        val parts = dateString.split("-")
        val year = parts[0].toInt()
        val month = parts[1].toInt()
        val day = parts[2].toInt()
        val localDate = LocalDate(year, month, day)
        return localDate.atStartOfDayIn(TimeZone.currentSystemDefault())
    }

    /**
     * Parse datetime string (yyyy-MM-ddTHH:mm:ss or ISO 8601) to Instant
     */
    fun parseDateTime(dateTimeString: String): Instant {
        return Instant.parse(dateTimeString)
    }

    /**
     * Get current timestamp as Instant
     */
    fun now(): Instant {
        return Clock.System.now()
    }

    /**
     * Calculate duration between two Instants
     */
    fun durationBetween(start: Instant, end: Instant): kotlin.time.Duration {
        return end - start
    }

    /**
     * Format duration to human-readable string
     */
    fun formatDuration(duration: kotlin.time.Duration): String {
        val days = duration.inWholeDays
        val hours = duration.inWholeHours % 24
        val minutes = duration.inWholeMinutes % 60

        return buildString {
            if (days > 0) append("${days}d ")
            if (hours > 0) append("${hours}h ")
            if (minutes > 0) append("${minutes}m")
        }.trim()
    }

    /**
     * Check if instant is in the past
     */
    fun isPast(instant: Instant): Boolean {
        return instant < Clock.System.now()
    }

    /**
     * Check if instant is in the future
     */
    fun isFuture(instant: Instant): Boolean {
        return instant > Clock.System.now()
    }

    /**
     * Add days to instant
     */
    fun addDays(instant: Instant, days: Int): Instant {
        return instant + days.days
    }

    /**
     * Add hours to instant
     */
    fun addHours(instant: Instant, hours: Int): Instant {
        return instant + hours.hours
    }

    /**
     * Add minutes to instant
     */
    fun addMinutes(instant: Instant, minutes: Int): Instant {
        return instant + minutes.minutes
    }

    /**
     * Subtract days from instant
     */
    fun subtractDays(instant: Instant, days: Int): Instant {
        return instant - days.days
    }

    /**
     * Check if two instants are on the same day
     */
    fun isSameDay(instant1: Instant, instant2: Instant): Boolean {
        val date1 = instant1.toLocalDateTime(TimeZone.currentSystemDefault()).date
        val date2 = instant2.toLocalDateTime(TimeZone.currentSystemDefault()).date
        return date1 == date2
    }

    /**
     * Get start of day for given instant
     */
    fun startOfDay(instant: Instant): Instant {
        val localDateTime = instant.toLocalDateTime(TimeZone.currentSystemDefault())
        val localDate = localDateTime.date
        return localDate.atStartOfDayIn(TimeZone.currentSystemDefault())
    }

    /**
     * Get end of day for given instant
     */
    fun endOfDay(instant: Instant): Instant {
        val nextDay = startOfDay(instant) + 1.days
        return nextDay - 1.seconds
    }
}
