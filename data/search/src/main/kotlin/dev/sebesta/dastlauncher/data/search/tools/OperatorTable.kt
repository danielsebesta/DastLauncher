package dev.sebesta.dastlauncher.data.search.tools

internal object OperatorTable {
    const val TOP_BINDING = 0
    const val NOT_BINDING = 21
    const val COMPARISON_BINDING = 30
    const val UNARY_MINUS_BINDING = 51
    private const val OR_BINDING = 10
    private const val AND_BINDING = 20
    private const val ADDITIVE_BINDING = 40
    private const val MULTIPLICATIVE_BINDING = 50
    private const val POWER_BINDING = 60

    private val or = InfixOperator(InfixOperator.OR, OR_BINDING, OR_BINDING + 1)
    private val and = InfixOperator(InfixOperator.AND, AND_BINDING, AND_BINDING + 1)
    private val plus = additive("+")
    private val minus = additive("-")
    private val times = multiplicative("*")
    private val divided = multiplicative("/")
    private val remainder = multiplicative("%")
    private val power = InfixOperator("^", POWER_BINDING, POWER_BINDING - 1)
    private val implicitTimes = InfixOperator("*", MULTIPLICATIVE_BINDING, MULTIPLICATIVE_BINDING + 1, implicit = true)
    private val comparisons = listOf("<", "<=", ">", ">=", "==", "!=").associateWith {
        InfixOperator(it, COMPARISON_BINDING, COMPARISON_BINDING + 1)
    }
    private val bitwise = BitwiseOperation.entries.associateWith {
        InfixOperator(it.name, it.binding, it.binding + 1, bitwise = it)
    }

    fun after(previous: Token?, next: Token?): InfixOperator? = when (next) {
        Token.Or -> or
        Token.And -> and
        is Token.Comparison -> comparisons[next.symbol]
        is Token.Operator -> arithmetic(next.symbol)
        is Token.Bitwise -> bitwise.getValue(next.operation)
        Token.Percent -> remainder
        Token.Of -> times.takeIf { previous == Token.Percent }
        else -> implicitTimes.takeIf { endsFactor(previous) && startsFactor(next) }
    }

    fun startsFactor(token: Token?): Boolean =
        token is Token.Open || token is Token.Function || token is Token.Constant

    private fun endsFactor(token: Token?): Boolean =
        token is Token.Number || token is Token.Close || token is Token.Constant

    private fun arithmetic(symbol: Char): InfixOperator? = when (symbol) {
        '+' -> plus
        '-' -> minus
        '*' -> times
        '/' -> divided
        '%' -> remainder
        '^' -> power
        else -> null
    }

    private fun additive(symbol: String) = InfixOperator(symbol, ADDITIVE_BINDING, ADDITIVE_BINDING + 1)

    private fun multiplicative(symbol: String) =
        InfixOperator(symbol, MULTIPLICATIVE_BINDING, MULTIPLICATIVE_BINDING + 1)
}
