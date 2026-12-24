package dev.sebesta.dastlauncher.data.search.tools

internal class SymbolScanner(private val argumentSeparator: Char) {
    fun scan(text: String, at: Int): Pair<Token, Int>? {
        val c = text[at]
        return when (c) {
            '<', '>' -> shiftSymbol(text, at) ?: signedSymbol(text, at)
            '!' -> signedSymbol(text, at)
            '*' -> if (text.getOrNull(at + 1) == '*') Token.Operator('^') to 2 else Token.Operator('*') to 1
            '=' -> if (text.getOrNull(at + 1) == '=') Token.Comparison("==") to 2 else null
            '&', '|' -> logicalSymbol(text, at)
            ';' -> if (argumentSeparator == ';') Token.ArgumentSeparator to 1 else null
            else -> single(c)?.let { it to 1 }
        }
    }

    private fun signedSymbol(text: String, at: Int): Pair<Token, Int> {
        val hasEquals = text.getOrNull(at + 1) == '='
        val token = when (text[at]) {
            '!' -> if (hasEquals) Token.Comparison("!=") else Token.Exclamation
            '<' -> Token.Comparison(if (hasEquals) "<=" else "<")
            else -> Token.Comparison(if (hasEquals) ">=" else ">")
        }
        return token to if (hasEquals) 2 else 1
    }

    private fun shiftSymbol(text: String, at: Int): Pair<Token, Int>? {
        if (text.getOrNull(at + 1) != text[at]) return null
        val operation = if (text[at] == '<') BitwiseOperation.ShiftLeft else BitwiseOperation.ShiftRight
        return Token.Bitwise(operation) to 2
    }

    private fun logicalSymbol(text: String, at: Int): Pair<Token, Int> {
        val isAnd = text[at] == '&'
        if (text.getOrNull(at + 1) == text[at]) return (if (isAnd) Token.And else Token.Or) to 2
        return Token.Bitwise(if (isAnd) BitwiseOperation.And else BitwiseOperation.Or) to 1
    }

    private fun single(c: Char): Token? = when (c) {
        '+' -> Token.Operator('+')
        '-', '−', '–' -> Token.Operator('-')
        '×', '·' -> Token.Operator('*')
        '/', '÷' -> Token.Operator('/')
        '^' -> Token.Operator('^')
        '(' -> Token.Open
        ')' -> Token.Close
        '%' -> Token.Percent
        '~' -> Token.Complement
        else -> null
    }
}
