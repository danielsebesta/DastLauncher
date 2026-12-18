package dev.sebesta.dastlauncher.data.search.tools

/**
 * Parses tokens into a tree by precedence climbing. Binding powers, weakest first: `or` 10, `and` 20, comparisons
 * 30, `+` and `-` 40, `*` and `/` and implicit multiplication 50, `^` 60 (right to left). Prefix `not` reads an
 * operand of binding power 21, so it covers a comparison but not `and`; prefix unary minus reads 51, so it covers
 * a power: "-2^2" is −4 (rules 45–46). Brackets and functions bind tightest, then the postfix `!` and `%`.
 * The sign `!` is factorial after an operand and negation before one.
 */
internal class ExpressionParser(private val tokens: List<Token>) {
    class Parsed(val tree: Node, val isCalculation: Boolean)

    private class Failure : Exception(null, null, false, false)

    private data class Operator(val symbol: String, val leftBinding: Int, val rightBinding: Int, val implicit: Boolean)

    private var position = 0
    private var hasOperator = false
    private var depth = 0

    /** Null when the text is not a complete expression. */
    fun parse(): Parsed? = try {
        val tree = expression(TOP_BINDING)
        if (position != tokens.size) throw Failure()
        Parsed(tree, hasOperator)
    } catch (_: Failure) {
        null
    }

    private fun expression(minimumBinding: Int): Node {
        // Deep nesting (brackets, prefix chains, long operator runs) must fail as "not a calculation",
        // never as a stack overflow in the parser or, later, the evaluator.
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
                left = combine(operator.symbol, left, expression(operator.rightBinding))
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

        else -> postfix()
    }

    private fun postfix(): Node {
        var node = primary()
        while (true) {
            node = when (peek()) {
                Token.Exclamation -> Node.Factorial(node)
                Token.Percent -> Node.Percent(node)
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
            is Token.Number -> Node.Number(token.value)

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

    /** The arguments of a call, up to its closing bracket. An empty list is left for the evaluator to refuse. */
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

    /** The binary operator at the cursor, or null at the end of this operand. Implicit multiplication is one. */
    private fun operator(): Operator? = when (val next = peek()) {
        Token.Or -> Operator("or", OR_BINDING, OR_BINDING + 1, implicit = false)

        Token.And -> Operator("and", AND_BINDING, AND_BINDING + 1, implicit = false)

        is Token.Comparison -> Operator(next.symbol, COMPARISON_BINDING, COMPARISON_BINDING + 1, implicit = false)

        is Token.Operator -> when (next.symbol) {
            '+', '-' -> Operator(next.symbol.toString(), ADDITIVE_BINDING, ADDITIVE_BINDING + 1, implicit = false)
            '*', '/' -> Operator(next.symbol.toString(), MULTIPLICATIVE_BINDING, MULTIPLICATIVE_BINDING + 1, false)
            '^' -> Operator("^", POWER_BINDING, POWER_BINDING - 1, implicit = false)
            else -> null
        }

        else -> if (isImplicit(next)) {
            Operator("*", MULTIPLICATIVE_BINDING, MULTIPLICATIVE_BINDING + 1, implicit = true)
        } else {
            null
        }
    }

    private fun isImplicit(token: Token?): Boolean {
        val starts = token is Token.Open || token is Token.Function || token is Token.Constant
        val previous = tokens.getOrNull(position - 1)
        val ends = previous is Token.Number || previous is Token.Close || previous is Token.Constant
        return starts && ends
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
    }
}

/** The node a binary operator builds; word and comparison operators have their own nodes. */
private fun combine(symbol: String, left: Node, right: Node): Node = when (symbol) {
    "or" -> Node.Or(left, right)
    "and" -> Node.And(left, right)
    "<", "<=", ">", ">=", "==", "!=" -> Node.Comparison(symbol, left, right)
    else -> Node.Binary(symbol.first(), left, right)
}
