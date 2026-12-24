package dev.sebesta.dastlauncher.data.search.tools

internal class ExpressionParser(private val tokens: List<Token>) {
    class Parsed(val tree: Node, val isCalculation: Boolean, val isProgrammer: Boolean)

    private class Failure : Exception(null, null, false, false)

    private var position = 0
    private var hasOperator = false
    private var isProgrammer = false
    private var depth = 0

    fun parse(): Parsed? = try {
        val tree = expression(OperatorTable.TOP_BINDING)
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
            val operator = OperatorTable.after(tokens.getOrNull(position - 1), peek())
            if (operator == null || operator.leftBinding < minimumBinding) {
                active = false
            } else {
                note(operator)
                left = operator.combine(left, expression(operator.rightBinding))
            }
        }
        return left
    }

    private fun note(operator: InfixOperator) {
        if (operator.implicit) {
            if (tokens[position - 1] is Token.Number) hasOperator = true
        } else {
            position++
            hasOperator = true
        }
        if (operator.bitwise != null) isProgrammer = true
    }

    private fun prefix(): Node = when (val next = peek()) {
        Token.Not, Token.Exclamation -> {
            position++
            hasOperator = true
            Node.Not(expression(OperatorTable.NOT_BINDING))
        }

        is Token.Operator if next.symbol == '-' -> {
            position++
            Node.Negate(expression(OperatorTable.UNARY_MINUS_BINDING))
        }

        Token.Complement -> {
            position++
            isProgrammer = true
            Node.Complement(expression(OperatorTable.UNARY_MINUS_BINDING))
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
                val inner = expression(OperatorTable.TOP_BINDING)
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
                arguments += expression(OperatorTable.TOP_BINDING)
                if (peek() != Token.ArgumentSeparator) break
                position++
            }
        }
        if (peek() != Token.Close) throw Failure()
        position++
        return arguments
    }

    private fun startsOperand(token: Token?): Boolean =
        token is Token.Number || token == Token.Complement || OperatorTable.startsFactor(token)

    private fun peek(): Token? = tokens.getOrNull(position)

    private fun fail(): Nothing = throw Failure()

    private companion object {
        const val MAX_DEPTH = 64
    }
}
