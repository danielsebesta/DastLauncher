package dev.sebesta.dastlauncher.data.search.tools

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.abs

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

            "cbrt" -> cubeRoot(argument)

            "abs" -> argument.abs()

            "rad" -> if (angle == AngleUnit.Degrees) argument.multiply(DEGREES_IN_RADIAN, PRECISION) else argument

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

private fun squareRoot(value: BigDecimal): BigDecimal {
    if (value.signum() == 0) return BigDecimal.ZERO
    var root = value.toDouble().let(Math::sqrt).takeIf { it.isFinite() && it > 0.0 }?.let { BigDecimal(it) }
        ?: BigDecimal.ONE.scaleByPowerOfTen(Math.floorDiv(value.precision() - value.scale() - 1, 2))
    repeat(NEWTON_STEPS) { root = root.add(value.divide(root, PRECISION)).divide(TWO, PRECISION) }
    return root.round(PRECISION)
}

private fun cubeRoot(value: BigDecimal): BigDecimal {
    if (value.signum() == 0) return BigDecimal.ZERO
    val exponent = Math.floorDiv(value.precision() - value.scale() - 1, CUBE)
    val mantissa = value.scaleByPowerOfTen(-exponent * CUBE)
    var root = BigDecimal(Math.cbrt(mantissa.toDouble()))
    repeat(NEWTON_STEPS) {
        root = root.multiply(TWO).add(mantissa.divide(root.multiply(root), PRECISION)).divide(THREE, PRECISION)
    }
    return root.scaleByPowerOfTen(exponent).round(CUBE_ROOT_PRECISION)
}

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
private val CUBE_ROOT_PRECISION = MathContext(30)
private val THREE = BigDecimal(3)
private const val CUBE = 3
private val DEGREES_IN_RADIAN = BigDecimal("57.295779513082320876798154814105170332405")
private const val NOISE = 1e-15
private const val TANGENT_POLE = 1e-15
