package dev.sebesta.dastlauncher.data.search.tools

internal class ExpressionParser(private val tokens: List<Token>) {
    class Parsed(val tree: Node, val isCalculation: Boolean, val isProgrammer: Boolean)

    private class Failure : Exception(null, null, false, false)

    private data class Operator(
        val symbol: String,
        val leftBinding: Int,
        val rightBinding: Int,
        val implicit: Boolean,
        val bitwise: BitwiseOperation? = null,
    )

    private var position = 0
    private var hasOperator = false
    private var isProgrammer = false
    private var depth = 0

    fun parse(): Parsed? = try {
        val tree = expression(TOP_BINDING)
        if (position != tokens.size) throw Failure()
        Parsed(tree, hasOperator || isProgrammer, isProgrammer)
    } catch (_: Failure) {
        null
    }

    private fun expression(minimumBinding: Int): Node {
        if (++depth > MAX_DEPTH) throw Failure()
        try {
            return expressionInner(minimumBinding)
        } finally {
            depth--
        }
    }

    private fun expressionInner(minimumBinding: Int): Node {
        var left = prefix()
        var active = true
        while (active) {
            val operator = operator()
            if (operator == null || operator.leftBinding < minimumBinding) {
                active = false
            } else {
                if (!operator.implicit) position++
                hasOperator = true
                if (operator.bitwise != null) isProgrammer = true
                left = combine(operator, left, expression(operator.rightBinding))
            }
        }
        return left
    }

    private fun prefix(): Node = when (val next = peek()) {
        Token.Not, Token.Exclamation -> {
            position++
            hasOperator = true
            Node.Not(expression(NOT_BINDING))
        }

        is Token.Operator if next.symbol == '-' -> {
            position++
            Node.Negate(expression(UNARY_MINUS_BINDING))
        }

        Token.Complement -> {
            position++
            isProgrammer = true
            Node.Complement(expression(UNARY_MINUS_BINDING))
        }

        else -> postfix()
    }

    private fun postfix(): Node {
        var node = primary()
        while (true) {
            node = when (peek()) {
                Token.Exclamation -> Node.Factorial(node)
                Token.Percent if !startsOperand(tokens.getOrNull(position + 1)) -> Node.Percent(node)
                else -> break
            }
            position++
            hasOperator = true
        }
        return node
    }

    private fun primary(): Node {
        val token = peek() ?: throw Failure()
        position++
        return when (token) {
            is Token.Number -> {
                if (token.hasBasePrefix) isProgrammer = true
                Node.Number(token.value)
            }

            is Token.Constant -> Node.Constant(token.name)

            is Token.BooleanLiteral -> Node.BooleanLiteral(token.value)

            is Token.Function -> {
                hasOperator = true
                Node.Call(token.name, argumentList())
            }

            Token.Open -> {
                hasOperator = true
                val inner = expression(TOP_BINDING)
                if (peek() != Token.Close) throw Failure()
                position++
                inner
            }

            else -> fail()
        }
    }

    private fun argumentList(): List<Node> {
        if (peek() != Token.Open) throw Failure()
        position++
        val arguments = ArrayList<Node>()
        if (peek() != Token.Close) {
            while (true) {
                arguments += expression(TOP_BINDING)
                if (peek() != Token.ArgumentSeparator) break
                position++
            }
        }
        if (peek() != Token.Close) throw Failure()
        position++
        return arguments
    }

    private fun operator(): Operator? = when (val next = peek()) {
        Token.Or -> Operator("or", OR_BINDING, OR_BINDING + 1, implicit = false)

        Token.And -> Operator("and", AND_BINDING, AND_BINDING + 1, implicit = false)

        is Token.Comparison -> Operator(next.symbol, COMPARISON_BINDING, COMPARISON_BINDING + 1, implicit = false)

        is Token.Operator -> when (next.symbol) {
            '+', '-' -> Operator(next.symbol.toString(), ADDITIVE_BINDING, ADDITIVE_BINDING + 1, implicit = false)
            '*', '/', '%' -> Operator(next.symbol.toString(), MULTIPLICATIVE_BINDING, MULTIPLICATIVE_BINDING + 1, false)
            '^' -> Operator("^", POWER_BINDING, POWER_BINDING - 1, implicit = false)
            else -> null
        }

        is Token.Bitwise -> next.operation.let {
            Operator(it.name, it.binding, it.binding + 1, implicit = false, bitwise = it)
        }

        Token.Percent -> Operator("%", MULTIPLICATIVE_BINDING, MULTIPLICATIVE_BINDING + 1, implicit = false)

        Token.Of -> Operator("*", MULTIPLICATIVE_BINDING, MULTIPLICATIVE_BINDING + 1, implicit = false)
            .takeIf { tokens.getOrNull(position - 1) == Token.Percent }

        else -> if (isImplicit(next)) {
            Operator("*", MULTIPLICATIVE_BINDING, MULTIPLICATIVE_BINDING + 1, implicit = true)
        } else {
            null
        }
    }

    private fun startsOperand(token: Token?): Boolean =
        token is Token.Number || token == Token.Complement || startsFactor(token)

    private fun startsFactor(token: Token?): Boolean =
        token is Token.Open || token is Token.Function || token is Token.Constant

    private fun isImplicit(token: Token?): Boolean {
        val previous = tokens.getOrNull(position - 1)
        val ends = previous is Token.Number || previous is Token.Close || previous is Token.Constant
        return startsFactor(token) && ends
    }

    private fun peek(): Token? = tokens.getOrNull(position)

    private fun fail(): Nothing = throw Failure()

    private companion object {
        const val TOP_BINDING = 0
        const val OR_BINDING = 10
        const val AND_BINDING = 20
        const val NOT_BINDING = 21
        const val COMPARISON_BINDING = 30
        const val ADDITIVE_BINDING = 40
        const val MULTIPLICATIVE_BINDING = 50
        const val UNARY_MINUS_BINDING = 51
        const val POWER_BINDING = 60
        const val MAX_DEPTH = 64

        fun combine(operator: Operator, left: Node, right: Node): Node = when {
            operator.bitwise != null -> Node.Bitwise(operator.bitwise, left, right)
            operator.symbol == "or" -> Node.Or(left, right)
            operator.symbol == "and" -> Node.And(left, right)
            operator.leftBinding == COMPARISON_BINDING -> Node.Comparison(operator.symbol, left, right)
            else -> Node.Binary(operator.symbol.first(), left, right)
        }
    }
}
