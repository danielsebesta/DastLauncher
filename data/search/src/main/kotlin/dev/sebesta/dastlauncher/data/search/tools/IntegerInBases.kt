package dev.sebesta.dastlauncher.data.search.tools

import java.math.BigDecimal
import java.math.BigInteger

internal object IntegerInBases {
    private const val WORD_BITS = 64
    private val WORD: BigInteger = BigInteger.ONE.shiftLeft(WORD_BITS)
    private val LOWEST: BigInteger = BigInteger.ONE.shiftLeft(WORD_BITS - 1).negate()
    private const val MAX_DIGITS = 20

    fun isWhole(value: BigDecimal): Boolean = value.signum() == 0 || value.stripTrailingZeros().scale() <= 0

    fun wordOf(value: BigDecimal): BigInteger? {
        if (!isWhole(value) || value.precision() - value.scale() > MAX_DIGITS) return null
        return value.toBigInteger().takeIf(::fitsWord)
    }

    fun fitsWord(value: BigInteger): Boolean = value >= LOWEST && value < WORD

    fun complement(value: BigInteger): BigInteger =
        if (value.bitLength() == WORD_BITS) WORD - BigInteger.ONE - value else value.not()

    fun lines(value: BigInteger, lead: Int): List<BaseLine> {
        val others = NumberBase.entries.map { it.radix }.filter { it != lead }
        return (listOf(lead) + others).map { BaseLine(it, digits(value, it)) }
    }

    private fun digits(value: BigInteger, radix: Int): String {
        val hasBitPattern = radix != NumberBase.Decimal.radix && NumberBase.ofRadix(radix) != null
        val shown = if (value.signum() < 0 && hasBitPattern) value + WORD else value
        return shown.toString(radix).uppercase()
    }
}
