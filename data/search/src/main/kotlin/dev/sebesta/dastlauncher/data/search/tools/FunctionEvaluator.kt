package dev.sebesta.dastlauncher.data.search.tools

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.abs

/** The calculator's functions (rule 45). [numeric] reads a node's number, or refuses a boolean. */
internal class FunctionEvaluator(
    private val angle: AngleUnit,
    private val numeric: (Node) -> BigDecimal,
) {
    fun call(function: String, arguments: List<Node>): BigDecimal = when (function) {
        "max", "min" -> extremum(function, arguments)
        "round" -> round(arguments)
        "floor" -> scaled(function, arguments, RoundingMode.FLOOR)
        "ceil", "ceiling" -> scaled(function, arguments, RoundingMode.CEILING)
        else -> singleFunction(function, arguments)
    }

    private fun singleFunction(function: String, arguments: List<Node>): BigDecimal {
        val argument = single(function, arguments)
        return when (function) {
            "sqrt" -> {
                if (argument.signum() < 0) throw CalculationException(CalculationError.OutsideDomain)
                squareRoot(argument)
            }

            "abs" -> argument.abs()

            "ln" -> logarithm(argument, base10 = false)

            "log" -> logarithm(argument, base10 = true)

            "sin" -> trigonometric(Math.sin(toRadians(argument)))

            "cos" -> trigonometric(Math.cos(toRadians(argument)))

            "tan" -> tangent(toRadians(argument))

            "asin" -> trigonometric(fromRadians(Math.asin(unit(argument))))

            "acos" -> trigonometric(fromRadians(Math.acos(unit(argument))))

            "atan" -> trigonometric(fromRadians(Math.atan(argument.toDouble())))

            else -> throw CalculationException(CalculationError.InvalidArguments)
        }
    }

    /** The one numeric argument of a function; any other count, or a boolean, is invalid (rule 50). */
    private fun single(function: String, arguments: List<Node>): BigDecimal {
        if (arguments.size != 1) throw CalculationException(CalculationError.InvalidArguments)
        return numeric(arguments.single())
    }

    private fun extremum(function: String, arguments: List<Node>): BigDecimal {
        if (arguments.isEmpty()) throw CalculationException(CalculationError.InvalidArguments)
        val values = arguments.map(numeric)
        return if (function == "max") values.maxOf { it } else values.minOf { it }
    }

    private fun round(arguments: List<Node>): BigDecimal {
        if (arguments.isEmpty() || arguments.size > 2) throw CalculationException(CalculationError.InvalidArguments)
        val value = numeric(arguments[0])
        if (arguments.size == 1) return value.setScale(0, RoundingMode.HALF_UP)
        return value.setScale(digits(numeric(arguments[1])), RoundingMode.HALF_UP)
    }

    /** The decimal places of a round: a whole number from −15 to 15. */
    private fun digits(value: BigDecimal): Int {
        val whole = value.stripTrailingZeros()
        val parsed = if (whole.scale() > 0) {
            null
        } else {
            try {
                whole.intValueExact()
            } catch (_: ArithmeticException) {
                null
            }
        }
        return parsed?.takeIf { it in MIN_DIGITS..MAX_DIGITS }
            ?: throw CalculationException(CalculationError.InvalidArguments)
    }

    private fun scaled(function: String, arguments: List<Node>, mode: RoundingMode): BigDecimal =
        single(function, arguments).setScale(0, mode)

    private fun toRadians(value: BigDecimal): Double =
        if (angle == AngleUnit.Degrees) Math.toRadians(value.toDouble()) else value.toDouble()

    private fun fromRadians(value: Double): Double =
        if (angle == AngleUnit.Degrees) Math.toDegrees(value) else value

    private companion object {
        const val MIN_DIGITS = -15
        const val MAX_DIGITS = 15
    }
}

/** `BigDecimal.sqrt` needs API 33; Newton iterations from a double guess reach 34 digits in a few steps. */
private fun squareRoot(value: BigDecimal): BigDecimal {
    if (value.signum() == 0) return BigDecimal.ZERO
    // The double guess underflows to zero for tiny values (1e-400) and overflows for huge ones;
    // both fall back to a guess scaled by the decimal exponent, which Newton refines the same way.
    var root = value.toDouble().let(Math::sqrt).takeIf { it.isFinite() && it > 0.0 }?.let { BigDecimal(it) }
        ?: BigDecimal.ONE.scaleByPowerOfTen(Math.floorDiv(value.precision() - value.scale() - 1, 2))
    repeat(NEWTON_STEPS) { root = root.add(value.divide(root, PRECISION)).divide(TWO, PRECISION) }
    return root.round(PRECISION)
}

/**
 * ln/log without losing tiny or huge arguments to double under/overflow: split the value into a
 * mantissa in [1, 10) and a power of ten, and add the exponent's share back.
 */
private fun logarithm(value: BigDecimal, base10: Boolean): BigDecimal {
    if (value.signum() <= 0) throw CalculationException(CalculationError.OutsideDomain)
    val exponent = value.precision() - value.scale() - 1
    val mantissa = value.scaleByPowerOfTen(-exponent).toDouble()
    val result = if (base10) {
        Math.log10(mantissa) + exponent
    } else {
        Math.log(mantissa) + exponent * Math.log(10.0)
    }
    return fromDouble(result)
}

private fun unit(value: BigDecimal): Double {
    if (value.abs() > BigDecimal.ONE) throw CalculationException(CalculationError.OutsideDomain)
    return value.toDouble()
}

private fun tangent(radians: Double): BigDecimal {
    if (abs(Math.cos(radians)) < TANGENT_POLE) throw CalculationException(CalculationError.OutsideDomain)
    return trigonometric(Math.tan(radians))
}

/** Rounds away binary noise such as sin(180°) = 1.2e-16, so exact answers read as exact. */
private fun trigonometric(value: Double): BigDecimal {
    if (abs(value) < NOISE) return BigDecimal.ZERO
    return fromDouble(value).round(TRIGONOMETRIC_PRECISION)
}

internal fun fromDouble(value: Double): BigDecimal {
    if (value.isNaN()) throw CalculationException(CalculationError.OutsideDomain)
    if (value.isInfinite()) throw CalculationException(CalculationError.TooLarge)
    return BigDecimal(value.toString())
}

private val TRIGONOMETRIC_PRECISION = MathContext(15)
private const val NOISE = 1e-15
private const val TANGENT_POLE = 1e-15
