package dev.sebesta.dastlauncher.data.search.tools

/**
 * Parses tokens into a tree. Precedence, highest first: brackets and functions; `!` and `%`; `^` (right to left);
 * unary minus; `*` and `/` and implicit multiplication; `+` and `-` (rule 46).
 */
internal class ExpressionParser(private val tokens: List<Token>) {
    class Parsed(val tree: Node, val isCalculation: Boolean)

    private class Failure : Exception(null, null, false, false)

    private var position = 0
    private var hasOperator = false

    /** Null when the text is not a complete expression. */
    fun parse(): Parsed? = try {
        val tree = expression()
        if (position != tokens.size) throw Failure()
        Parsed(tree, hasOperator)
    } catch (_: Failure) {
        null
    }

    private fun expression(): Node {
        var left = term()
        while (true) {
            val operator = peek().asAdditive() ?: break
            position++
            hasOperator = true
            left = Node.Binary(operator.symbol, left, term())
        }
        return left
    }

    private fun term(): Node {
        var left = unary()
        while (true) {
            val next = peek()
            if (next is Token.Operator && (next.symbol == '*' || next.symbol == '/')) {
                position++
                hasOperator = true
                left = Node.Binary(next.symbol, left, unary())
            } else if (startsImplicitFactor(next) && endsImplicitFactor(tokens.getOrNull(position - 1))) {
                hasOperator = true
                left = Node.Binary('*', left, unary())
            } else {
                break
            }
        }
        return left
    }

    private fun unary(): Node {
        val next = peek()
        if (next is Token.Operator && next.symbol == '-') {
            position++
            return Node.Negate(unary())
        }
        return power()
    }

    private fun power(): Node {
        val base = postfix()
        val next = peek()
        if (next is Token.Operator && next.symbol == '^') {
            position++
            hasOperator = true
            return Node.Binary('^', base, exponent())
        }
        return base
    }

    private fun exponent(): Node {
        val next = peek()
        if (next is Token.Operator && next.symbol == '-') {
            position++
            return Node.Negate(exponent())
        }
        return power()
    }

    private fun postfix(): Node {
        var node = primary()
        while (true) {
            node = when (peek()) {
                Token.Factorial -> Node.Factorial(node)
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

            is Token.Function -> {
                hasOperator = true
                if (peek() != Token.Open) throw Failure()
                position++
                Node.Call(token.name, bracketed())
            }

            Token.Open -> {
                hasOperator = true
                bracketed()
            }

            else -> fail()
        }
    }

    private fun bracketed(): Node {
        val inner = expression()
        if (peek() != Token.Close) throw Failure()
        position++
        return inner
    }

    private fun peek(): Token? = tokens.getOrNull(position)

    private fun fail(): Nothing = throw Failure()
}

private fun Token?.asAdditive(): Token.Operator? =
    (this as? Token.Operator)?.takeIf { it.symbol == '+' || it.symbol == '-' }

private fun startsImplicitFactor(token: Token?) =
    token is Token.Open || token is Token.Function || token is Token.Constant

private fun endsImplicitFactor(token: Token?) =
    token is Token.Number || token is Token.Close || token is Token.Constant
