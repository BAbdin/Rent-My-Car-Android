package rentmycar.app.core.utils

import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

/**
 * Utility object for price calculations and formatting
 */
object PriceUtils {

    private val euroFormat = NumberFormat.getCurrencyInstance(Locale("nl", "NL"))

    /**
     * Format price to Euro currency string
     * @param amount The amount as BigDecimal
     * @return Formatted string like "€ 25,50"
     */
    fun formatToEuro(amount: BigDecimal): String {
        return euroFormat.format(amount)
    }

    /**
     * Format price to Euro currency string
     * @param amount The amount as Double
     * @return Formatted string like "€ 25,50"
     */
    fun formatToEuro(amount: Double): String {
        return euroFormat.format(amount)
    }

    /**
     * Calculate total rental price
     * @param pricePerDay Daily rental price
     * @param numberOfDays Number of rental days
     * @param pricePerKm Price per kilometer
     * @param kilometers Expected kilometers
     * @return Total price
     */
    fun calculateRentalPrice(
        pricePerDay: BigDecimal,
        numberOfDays: Int,
        pricePerKm: BigDecimal,
        kilometers: Int
    ): BigDecimal {
        val dayPrice = pricePerDay.multiply(BigDecimal(numberOfDays))
        val kmPrice = pricePerKm.multiply(BigDecimal(kilometers))
        return dayPrice.add(kmPrice)
    }

    /**
     * Parse price string to BigDecimal
     * @param priceString Price string (can include currency symbols)
     * @return BigDecimal or null if parsing fails
     */
    fun parsePriceString(priceString: String): BigDecimal? {
        return try {
            val cleaned = priceString.replace("[^0-9.,]".toRegex(), "")
                .replace(",", ".")
            BigDecimal(cleaned)
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Calculate price per kilometer from total and distance
     */
    fun calculatePricePerKm(totalPrice: BigDecimal, kilometers: Int): BigDecimal {
        if (kilometers <= 0) return BigDecimal.ZERO
        return totalPrice.divide(BigDecimal(kilometers), 2, java.math.RoundingMode.HALF_UP)
    }
}
