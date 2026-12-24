package dev.sebesta.dastlauncher.data.search.tools

import java.math.BigDecimal
import java.math.MathContext
import kotlin.math.abs

internal class Trigonometry(private val angle: AngleUnit) {
    fun call(function: String, argument: BigDecimal): BigDecimal? = when (function) {
        "sin" -> rounded(Math.sin(toRadians(argument)))
        "cos" -> rounded(Math.cos(toRadians(argument)))
        "tan" -> tangent(toRadians(argument))
        "asin" -> rounded(fromRadians(Math.asin(unit(argument))))
        "acos" -> rounded(fromRadians(Math.acos(unit(argument))))
        "atan" -> rounded(fromRadians(Math.atan(argument.toDouble())))
        else -> null
    }

    private fun toRadians(value: BigDecimal): Double =
        if (angle == AngleUnit.Degrees) Math.toRadians(value.toDouble()) else value.toDouble()

    private fun fromRadians(value: Double): Double = if (angle == AngleUnit.Degrees) Math.toDegrees(value) else value

    private companion object {
        val PRECISION = MathContext(15)
        const val NOISE = 1e-15
        const val POLE = 1e-15

        fun unit(value: BigDecimal): Double {
            if (value.abs() > BigDecimal.ONE) throw CalculationException(CalculationError.OutsideDomain)
            return value.toDouble()
        }

        fun tangent(radians: Double): BigDecimal {
            if (abs(Math.cos(radians)) < POLE) throw CalculationException(CalculationError.OutsideDomain)
            return rounded(Math.tan(radians))
        }

        fun rounded(value: Double): BigDecimal {
            if (abs(value) < NOISE) return BigDecimal.ZERO
            return fromDouble(value).round(PRECISION)
        }
    }
}
