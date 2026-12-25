package dev.sebesta.dastlauncher.data.search.tools

import java.math.BigDecimal
import java.math.BigInteger

internal object BitwiseEvaluator {
    private val SHIFTS = 0..63

    fun evaluate(operation: BitwiseOperation, left: BigDecimal, right: BigDecimal): BigDecimal {
        val first = word(left)
        val second = word(right)
        val result = when (operation) {
            BitwiseOperation.And -> first.and(second)
            BitwiseOperation.Or -> first.or(second)
            BitwiseOperation.Xor -> first.xor(second)
            BitwiseOperation.ShiftLeft -> first.shiftLeft(places(second))
            BitwiseOperation.ShiftRight -> first.shiftRight(places(second))
        }
        if (!IntegerInBases.fitsWord(result)) throw CalculationException(CalculationError.TooLarge)
        return BigDecimal(result)
    }

    fun complement(value: BigDecimal): BigDecimal = BigDecimal(IntegerInBases.complement(word(value)))

    private fun word(value: BigDecimal): BigInteger {
        if (!IntegerInBases.isWhole(value)) throw CalculationException(CalculationError.InvalidArguments)
        return IntegerInBases.wordOf(value) ?: throw CalculationException(CalculationError.TooLarge)
    }

    private fun places(value: BigInteger): Int =
        value.takeIf { it.bitLength() < Int.SIZE_BITS }?.toInt()?.takeIf { it in SHIFTS }
            ?: throw CalculationException(CalculationError.InvalidArguments)
}
