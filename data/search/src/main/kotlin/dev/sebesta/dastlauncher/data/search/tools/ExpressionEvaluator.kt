package dev.sebesta.dastlauncher.data.search.tools

import java.math.BigDecimal
import java.math.BigInteger
import java.math.MathContext

internal class ExpressionEvaluator(private val angle: AngleUnit) {
    sealed interface Value {
        data class Number(val value: BigDecimal) : Value

        data class Bool(val value: Boolean) : Value
    }

    private val functions = FunctionEvaluator(angle) { numeric(it) }

    fun evaluate(node: Node): Value = when (node) {
        is Node.Number -> Value.Number(checked(node.value))
        is Node.Constant -> Value.Number(checked(if (node.name == "e") E else PI))
        is Node.BooleanLiteral -> Value.Bool(node.value)
        is Node.Not, is Node.Comparison, is Node.And, is Node.Or -> Value.Bool(logical(node))
        else -> Value.Number(arithmetic(node))
    }

    private fun logical(node: Node): Boolean = when (node) {
        is Node.Not -> !boolean(node.operand)
        is Node.Comparison -> comparison(node)
        is Node.And -> boolean(node.left) && boolean(node.right)
        is Node.Or -> boolean(node.left) || boolean(node.right)
        else -> throw CalculationException(CalculationError.InvalidArguments)
    }

    private fun arithmetic(node: Node): BigDecimal = when (node) {
        is Node.Negate -> checked(numeric(node.operand).negate())
        is Node.Binary -> checked(binary(node))
        is Node.Bitwise -> BitwiseEvaluator.evaluate(node.operation, numeric(node.left), numeric(node.right))
        is Node.Complement -> BitwiseEvaluator.complement(numeric(node.operand))
        is Node.Factorial -> checked(factorial(numeric(node.operand)))
        is Node.Percent -> checked(numeric(node.operand).movePointLeft(2))
        is Node.Call -> checked(functions.call(node.function, node.arguments))
        else -> throw CalculationException(CalculationError.InvalidArguments)
    }

    private fun numeric(node: Node): BigDecimal = when (val value = evaluate(node)) {
        is Value.Number -> value.value
        is Value.Bool -> throw CalculationException(CalculationError.InvalidArguments)
    }

    private fun boolean(node: Node): Boolean = when (val value = evaluate(node)) {
        is Value.Bool -> value.value
        is Value.Number -> throw CalculationException(CalculationError.InvalidArguments)
    }

    private fun binary(node: Node.Binary): BigDecimal {
        val left = numeric(node.left)
        val right = node.right
        if ((node.symbol == '+' || node.symbol == '-') && right is Node.Percent) {
            val fraction = numeric(right.operand).movePointLeft(2)
            val factor = if (node.symbol == '+') BigDecimal.ONE.add(fraction) else BigDecimal.ONE.subtract(fraction)
            return left.multiply(factor)
        }
        val rightValue = numeric(right)
        return when (node.symbol) {
            '+' -> left.add(rightValue)
            '-' -> left.subtract(rightValue)
            '*' -> left.multiply(rightValue)
            '/' -> divide(left, rightValue)
            '%' -> remainder(left, rightValue)
            else -> power(left, rightValue)
        }
    }

    private fun comparison(node: Node.Comparison): Boolean {
        val left = evaluate(node.left)
        val right = evaluate(node.right)
        return when {
            left is Value.Number && right is Value.Number -> compareNumbers(node.symbol, left.value, right.value)

            left is Value.Bool && right is Value.Bool && (node.symbol == "==" || node.symbol == "!=") ->
                (left.value == right.value) == (node.symbol == "==")

            else -> throw CalculationException(CalculationError.InvalidArguments)
        }
    }

    private fun compareNumbers(symbol: String, left: BigDecimal, right: BigDecimal): Boolean {
        val order = left.compareTo(right)
        return when (symbol) {
            "<" -> order < 0
            "<=" -> order <= 0
            ">" -> order > 0
            ">=" -> order >= 0
            "==" -> order == 0
            else -> order != 0
        }
    }
}

private fun divide(left: BigDecimal, right: BigDecimal): BigDecimal {
    if (right.signum() == 0) throw CalculationException(CalculationError.DivisionByZero)
    return left.divide(right, PRECISION)
}

private fun remainder(left: BigDecimal, right: BigDecimal): BigDecimal {
    if (right.signum() == 0) throw CalculationException(CalculationError.DivisionByZero)
    return left.remainder(right)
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

private fun checked(value: BigDecimal): BigDecimal {
    if (value.precision() - value.scale() > MAX_MAGNITUDE_DIGITS) {
        throw CalculationException(CalculationError.TooLarge)
    }
    return if (value.precision() > MAX_PRECISION) value.round(PRECISION) else value
}

internal val PRECISION = MathContext(34)
private val MAX_EXACT_EXPONENT = BigDecimal(100_000)
private val MAX_FACTORIAL = BigDecimal(170)
private const val MAX_MAGNITUDE_DIGITS = 309
private const val MAX_PRECISION = 60
internal const val NEWTON_STEPS = 6
internal val TWO = BigDecimal(2)
private val PI = BigDecimal("3.14159265358979323846264338327950288")
private val E = BigDecimal("2.71828182845904523536028747135266250")
