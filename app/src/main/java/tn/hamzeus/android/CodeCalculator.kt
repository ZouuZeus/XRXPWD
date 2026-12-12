package tn.hamzeus.android

import kotlin.math.floor
import java.lang.Double.doubleToRawLongBits
import java.lang.Double.longBitsToDouble

/**
 * Zeus Password Reset - 12-Digit Code Calculator
 * Kotlin port of the Xerox Admin Password Reset Tool algorithm
 *
 * Computes a 12-digit code using the formula:
 * result = (PAGE_COUNT_WCHAR + serial_last6 + page_divisor) * MULTIPLIER
 *
 * The first 4 digits are forced to "4343"
 */
object CodeCalculator {

    private const val CODE_PREFIX = "4343"
    private const val DEFAULT_FAMILY = "First"

    // Family constant tables (from binary analysis)
    // Multipliers stored as raw 64-bit IEEE 754 double bits (lo32, hi32)
    private val families = mapOf(
        "First" to FamilyConfig(
            pageCountWchar = 0x0450,  // 1104
            multiplierBits = 0x409E4A851EB851ECL
        ),
        "Second" to FamilyConfig(
            pageCountWchar = 0x03ED,  // 1005
            multiplierBits = 0x406839EDD052934BL
        ),
        "Third" to FamilyConfig(
            pageCountWchar = 0x038F,  // 911
            multiplierBits = 0x409011851EB851ECL
        )
    )

    data class FamilyConfig(
        val pageCountWchar: Int,
        val multiplierBits: Long
    )

    /**
     * Converts 64-bit IEEE 754 double bits to Double
     */
    private fun bitsToDouble(bits: Long): Double = longBitsToDouble(bits)

    /**
     * Detects family from serial number (always "First" based on binary analysis)
     */
    fun detectFamily(serialNumber: String): String {
        return DEFAULT_FAMILY
    }

    /**
     * Computes the 12-digit reset code
     *
     * @param serialNumber The device serial number (rightmost 6 digits used)
     * @param pageCount The page count / total impressions
     * @param family Optional family override ("First", "Second", "Third")
     * @return 12-digit code string with "4343" prefix
     */
    fun computeCode(
        serialNumber: String,
        pageCount: Int,
        family: String? = null
    ): String {
        val selectedFamily = family?.takeIf { it.isNotBlank() } ?: detectFamily(serialNumber)
        val config = families[selectedFamily]
            ?: throw IllegalArgumentException("Unknown family: $selectedFamily. Use First/Second/Third")

        // Step 1: Get last 6 digits of serial number
        val last6Str = if (serialNumber.length >= 6) serialNumber.substring(serialNumber.length - 6) else serialNumber
        val serialLast6 = last6Str.toDouble()

        // Step 2: Calculate page divisor (only for "First" family)
        val pageDivisor = if (selectedFamily == "First") {
            floor(pageCount.toDouble() / 100.0)
        } else {
            0.0
        }

        // Step 3: Apply formula
        // result = (page_count_wchar + serial_last6 + page_divisor) * multiplier
        val pageCountWchar = config.pageCountWchar.toDouble()
        val multiplier = bitsToDouble(config.multiplierBits)
        val result = (pageCountWchar + serialLast6 + pageDivisor) * multiplier

        // Step 4: Integer part, normalized to 12 digits with 4343 prefix
        val resultInt = floor(result).toLong()
        val resultStr = resultInt.toString().padStart(12, '0').takeLast(12)
        return CODE_PREFIX + resultStr.substring(CODE_PREFIX.length)
    }
}