package com.example.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

enum class AmountUnit(
    val key: String,
    val label: String,
    val multiplier: Double,
    val hint: String
) {
    RUPEE("RUPEE", "₹", 1.0, "e.g. 10000000"),
    LAC("LAC", "Lac", 100_000.0, "e.g. 75"),
    CR("CR", "Cr", 10_000_000.0, "e.g. 1");

    companion object {
        fun fromKey(key: String?): AmountUnit =
            entries.firstOrNull { it.key == key } ?: CR
    }
}

object IndianFormat {
    private val indianSymbols = DecimalFormatSymbols(Locale.ENGLISH)

    /**
     * Formats a number using the Indian numbering system:
     * 10000000 -> "1,00,00,000"
     * 20000 -> "20,000"
     */
    fun formatIndianNumber(value: Double, maxDecimals: Int = 0): String {
        if (!value.isFinite()) return "0"
        val isNegative = value < 0
        val absVal = abs(value)

        val formatted = if (maxDecimals == 0) {
            formatIntegerIndian(absVal.roundToLong())
        } else {
            val scale = DecimalFormat("#." + "#".repeat(maxDecimals), indianSymbols).format(absVal)
            val parts = scale.split('.')
            val intPart = formatIntegerIndian(parts[0].toLongOrNull() ?: 0L)
            if (parts.size == 2 && parts[1].isNotEmpty()) "$intPart.${parts[1]}" else intPart
        }
        return if (isNegative) "-$formatted" else formatted
    }

    private fun formatIntegerIndian(number: Long): String {
        val str = number.toString()
        if (str.length <= 3) return str
        val lastThree = str.takeLast(3)
        val rest = str.dropLast(3)
        val groupedRest = rest.reversed().chunked(2).joinToString(",").reversed()
        return "$groupedRest,$lastThree"
    }

    fun formatRupees(amountRupees: Double): String = "₹${formatIndianNumber(amountRupees, 0)}"

    fun formatCompactRupees(amountRupees: Double): String {
        if (!amountRupees.isFinite() || amountRupees <= 0.0) return "₹0"
        return when {
            amountRupees >= 10_000_000.0 -> {
                val cr = amountRupees / 10_000_000.0
                "₹${trimDecimal(cr, 2)} Cr"
            }
            amountRupees >= 100_000.0 -> {
                val lac = amountRupees / 100_000.0
                "₹${trimDecimal(lac, 2)} Lac"
            }
            amountRupees >= 1_000.0 -> "₹${formatIndianNumber(amountRupees, 0)}"
            else -> "₹${trimDecimal(amountRupees, 0)}"
        }
    }

    fun formatArea(areaSqFt: Double): String {
        if (!areaSqFt.isFinite() || areaSqFt <= 0.0) return "0 sq.ft"
        return "${formatIndianNumber(areaSqFt, 2)} sq.ft"
    }

    fun formatRate(ratePerSqFt: Double): String {
        if (!ratePerSqFt.isFinite() || ratePerSqFt <= 0.0) return "₹0 / sq.ft"
        return "₹${formatIndianNumber(ratePerSqFt, 0)} / sq.ft"
    }

    fun formatPlainEditableNumber(value: Double): String {
        if (!value.isFinite() || value <= 0.0) return ""
        return if (abs(value - value.roundToLong()) < 0.005) {
            value.roundToLong().toString()
        } else {
            trimDecimal(value, 2)
        }
    }

    fun parseNumericInput(raw: String): Double? {
        val cleaned = raw.trim().replace(",", "").replace("₹", "").replace(" ", "")
        if (cleaned.isEmpty()) return null
        return cleaned.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 }
    }

    /**
     * Converts text input and selected unit into full rupees.
     * For example: ("1", CR) -> 10_000_000.0; ("75", LAC) -> 7_500_000.0; ("5000000", RUPEE) -> 5_000_000.0
     */
    fun toRupees(input: String, unit: AmountUnit): Double? {
        val num = parseNumericInput(input) ?: return null
        return num * unit.multiplier
    }

    fun calculateRatePerSqFt(amountRupees: Double?, areaSqFt: Double?): Double? {
        if (amountRupees == null || areaSqFt == null) return null
        if (amountRupees <= 0.0 || areaSqFt <= 0.0) return null
        val rate = amountRupees / areaSqFt
        return if (rate.isFinite()) rate else null
    }

    private fun trimDecimal(value: Double, maxDecimals: Int): String {
        val pattern = if (maxDecimals <= 0) "0" else "0." + "#".repeat(maxDecimals)
        return DecimalFormat(pattern, indianSymbols).format(value)
    }
}
