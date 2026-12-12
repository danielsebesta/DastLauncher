package dev.sebesta.dastlauncher.data.search.tools

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

/** Writes results: few significant digits, no grouping, the locale's decimal separator (rules 49 and 54). */
internal class NumberFormatter(private val locale: NumberLocale) {
    /**
     * Writes a number exactly as scanned, for echoing the input: no rounding, no grouping and no scientific
     * notation, but the locale's decimal separator, so the shown expression matches the evaluated value.
     */
    fun formatExact(value: BigDecimal): String {
        if (value.signum() == 0) return "0"
        return value.stripTrailingZeros().toPlainString().replace('.', locale.decimal)
    }

    fun format(value: BigDecimal, significantDigits: Int): String {
        if (value.signum() == 0) return "0"
        val rounded = value.round(MathContext(significantDigits, RoundingMode.HALF_EVEN)).stripTrailingZeros()
        val exponent = rounded.precision() - rounded.scale() - 1
        val text = if (exponent < MIN_PLAIN_EXPONENT || exponent >= MAX_PLAIN_EXPONENT) {
            scientific(rounded, exponent)
        } else {
            rounded.toPlainString()
        }
        return text.replace('.', locale.decimal)
    }

    private fun scientific(value: BigDecimal, exponent: Int): String {
        val digits = value.unscaledValue().abs().toString()
        val mantissa = if (digits.length > 1) "${digits[0]}.${digits.substring(1)}" else digits
        val sign = if (value.signum() < 0) "-" else ""
        return "$sign${mantissa}e$exponent"
    }

    private companion object {
        const val MIN_PLAIN_EXPONENT = -9
        const val MAX_PLAIN_EXPONENT = 15
    }
}
