package dev.sebesta.dastlauncher.data.search.tools

import java.math.BigDecimal
import java.math.BigInteger
import java.math.MathContext
import kotlin.math.abs

/** Evaluates a tree. `+`, `-` and `*` on decimals are exact; everything else keeps 34 significant digits or more. */
internal class ExpressionEvaluator(private val angle: AngleUnit) {
    fun evaluate(node: Node): BigDecimal = checked(
        when (node) {
            is Node.Number -> node.value
            is Node.Constant -> if (node.name == "e") E else PI
            is Node.Negate -> evaluate(node.operand).negate()
            is Node.Binary -> binary(node)
            is Node.Factorial -> factorial(evaluate(node.operand))
            is Node.Percent -> evaluate(node.operand).movePointLeft(2)
            is Node.Call -> call(node.function, evaluate(node.argument))
        },
    )

    private fun binary(node: Node.Binary): BigDecimal {
        val left = evaluate(node.left)
        val right = node.right
        if ((node.symbol == '+' || node.symbol == '-') && right is Node.Percent) {
            // "200 + 15%" is 200 plus 15 % of 200 (rule 47).
            val fraction = evaluate(right.operand).movePointLeft(2)
            val factor = if (node.symbol == '+') BigDecimal.ONE.add(fraction) else BigDecimal.ONE.subtract(fraction)
            return left.multiply(factor)
        }
        val rightValue = evaluate(right)
        return when (node.symbol) {
            '+' -> left.add(rightValue)
            '-' -> left.subtract(rightValue)
            '*' -> left.multiply(rightValue)
            '/' -> divide(left, rightValue)
            else -> power(left, rightValue)
        }
    }

    private fun call(function: String, argument: BigDecimal): BigDecimal = when (function) {
        "sqrt" -> {
            if (argument.signum() < 0) throw CalculationException(CalculationError.OutsideDomain)
            squareRoot(argument)
        }

        "abs" -> argument.abs()

        "ln" -> fromDouble(Math.log(positive(argument)))

        "log" -> fromDouble(Math.log10(positive(argument)))

        "sin" -> trigonometric(Math.sin(toRadians(argument)))

        "cos" -> trigonometric(Math.cos(toRadians(argument)))

        "tan" -> tangent(toRadians(argument))

        "asin" -> trigonometric(fromRadians(Math.asin(unit(argument))))

        "acos" -> trigonometric(fromRadians(Math.acos(unit(argument))))

        else -> trigonometric(fromRadians(Math.atan(argument.toDouble())))
    }

    private fun toRadians(value: BigDecimal): Double =
        if (angle == AngleUnit.Degrees) Math.toRadians(value.toDouble()) else value.toDouble()

    private fun fromRadians(value: Double): Double =
        if (angle == AngleUnit.Degrees) Math.toDegrees(value) else value
}

private fun divide(left: BigDecimal, right: BigDecimal): BigDecimal {
    if (right.signum() == 0) throw CalculationException(CalculationError.DivisionByZero)
    return left.divide(right, PRECISION)
}

private fun power(base: BigDecimal, exponent: BigDecimal): BigDecimal {
    val whole = exponent.stripTrailingZeros().scale() <= 0
    if (whole && exponent.abs() <= MAX_EXACT_EXPONENT) {
        val count = exponent.toInt()
        if (count >= 0) return base.pow(count, PRECISION)
        if (base.signum() == 0) throw CalculationException(CalculationError.DivisionByZero)
        return BigDecimal.ONE.divide(base.pow(-count, PRECISION), PRECISION)
    }
    if (base.signum() < 0) throw CalculationException(CalculationError.OutsideDomain)
    return fromDouble(Math.pow(base.toDouble(), exponent.toDouble()))
}

private fun factorial(value: BigDecimal): BigDecimal {
    val whole = value.stripTrailingZeros().scale() <= 0
    if (!whole || value.signum() < 0 || value > MAX_FACTORIAL) {
        throw CalculationException(CalculationError.OutsideDomain)
    }
    var product = BigInteger.ONE
    for (n in 2..value.toInt()) product = product.multiply(BigInteger.valueOf(n.toLong()))
    return BigDecimal(product)
}

/** `BigDecimal.sqrt` needs API 33; Newton iterations from a double guess reach 34 digits in a few steps. */
private fun squareRoot(value: BigDecimal): BigDecimal {
    if (value.signum() == 0) return BigDecimal.ZERO
    var root = value.toDouble().let(Math::sqrt).takeIf { it.isFinite() }?.let { BigDecimal(it) }
        ?: BigDecimal.ONE.scaleByPowerOfTen((value.precision() - value.scale()) / 2)
    repeat(NEWTON_STEPS) { root = root.add(value.divide(root, PRECISION)).divide(TWO, PRECISION) }
    return root.round(PRECISION)
}

private fun positive(value: BigDecimal): Double {
    if (value.signum() <= 0) throw CalculationException(CalculationError.OutsideDomain)
    return value.toDouble()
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

private fun fromDouble(value: Double): BigDecimal {
    if (value.isNaN()) throw CalculationException(CalculationError.OutsideDomain)
    if (value.isInfinite()) throw CalculationException(CalculationError.TooLarge)
    return BigDecimal(value.toString())
}

private fun checked(value: BigDecimal): BigDecimal {
    if (value.precision() - value.scale() > MAX_MAGNITUDE_DIGITS) {
        throw CalculationException(CalculationError.TooLarge)
    }
    return if (value.precision() > MAX_PRECISION) value.round(PRECISION) else value
}

private val PRECISION = MathContext(34)
private val TRIGONOMETRIC_PRECISION = MathContext(15)
private val MAX_EXACT_EXPONENT = BigDecimal(100_000)
private val MAX_FACTORIAL = BigDecimal(170)
private const val MAX_MAGNITUDE_DIGITS = 309
private const val MAX_PRECISION = 60
private const val NEWTON_STEPS = 6
private val TWO = BigDecimal(2)
private const val NOISE = 1e-15
private const val TANGENT_POLE = 1e-15
private val PI = BigDecimal("3.14159265358979323846264338327950288")
private val E = BigDecimal("2.71828182845904523536028747135266250")
