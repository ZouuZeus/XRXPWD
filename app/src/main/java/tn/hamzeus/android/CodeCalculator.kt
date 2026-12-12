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
    private val families = mapOf(
        "First" to FamilyConfig(
            pageCountWchar = 0x0450,  // 1104
            multiplier = makeDouble(0x1EB851EC, 0x409E4A85L)
        ),
        "Second" to FamilyConfig(
            pageCountWchar = 0x03ED,  // 1005
            multiplier = makeDouble(0xD052934B, 0x406839EDL)
        ),
        "Third" to FamilyConfig(
            pageCountWchar = 0x038F,  // 911
            multiplier = makeDouble(0x1EB851EC, 0x40901185L)
        )
    )

    data class FamilyConfig(
        val pageCountWchar: Int,
        val multiplier: Double
    )

    /**
     * Packs two 32-bit integers into an IEEE 754 double (little-endian)
     */
    private fun makeDouble(lo: Int, hi: Int): Double {
        val raw = (hi.toLong() shl 32) or (lo.toLong() and 0xFFFFFFFFL)
        return longBitsToDouble(raw)
    }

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
        val result = (pageCountWchar + serialLast6 + pageDivisor) * config.multiplier

        // Step 4: Integer part, normalized to 12 digits with 4343 prefix
        val resultInt = floor(result).toLong()
        val resultStr = resultInt.toString().padStart(12, '0').takeLast(12)
        return CODE_PREFIX + resultStr.substring(CODE_PREFIX.length)
    }
}