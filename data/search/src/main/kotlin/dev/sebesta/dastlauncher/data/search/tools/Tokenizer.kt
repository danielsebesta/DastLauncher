package dev.sebesta.dastlauncher.data.search.tools

internal class Tokenizer(
    private val numbers: NumberScanner,
    private val locale: NumberLocale,
) {
    private val argumentSeparator: Char = if (locale.decimal == ',') ';' else ','
    private val names = NameScanner()

    private val functionBrackets = ArrayList<Boolean>()
    private var functionPending = false

    fun tokenize(text: String): List<Token>? {
        functionBrackets.clear()
        functionPending = false
        val tokens = ArrayList<Token>()
        var at = 0
        var failed = false
        while (at < text.length && !failed) {
            if (text[at].isWhitespace()) {
                at++
            } else {
                val next = step(text, at, tokens)
                if (next == null) failed = true else at = next
            }
        }
        return if (failed) null else tokens
    }

    private fun step(text: String, at: Int, into: MutableList<Token>): Int? {
        val c = text[at]
        return when {
            isSeparatorComma(c) -> {
                into += Token.ArgumentSeparator
                functionPending = false
                at + 1
            }

            c.isDigit() ||
                ((c == '.' || c == ',') && text.getOrNull(at + 1)?.isDigit() == true) -> numberEnd(text, at, into)

            c.isLetter() -> wordEnd(text, at, into)

            else -> symbolEnd(text, at, into)
        }
    }

    private fun numberEnd(text: String, at: Int, into: MutableList<Token>): Int? {
        val stopAtComma = argumentSeparator == ',' && functionBrackets.lastOrNull() == true
        val prefixed = PrefixedInteger.scan(text, at)
        val scanned = prefixed ?: numbers.scan(text, at, stopAtComma) ?: return null
        into += Token.Number(scanned.value, hasBasePrefix = prefixed != null)
        functionPending = false
        return scanned.end
    }

    private fun wordEnd(text: String, at: Int, into: MutableList<Token>): Int? {
        val end = letterRunEnd(text, at)
        if (!names.scan(text.substring(at, end).lowercase(), into)) return null
        functionPending = into.lastOrNull() is Token.Function
        return end
    }

    private fun symbolEnd(text: String, at: Int, into: MutableList<Token>): Int? {
        val (token, length) = symbol(text, at) ?: return null
        into += token
        bracket(token)
        return at + length
    }

    private fun bracket(token: Token) {
        when (token) {
            Token.Open -> {
                functionBrackets += functionPending
                functionPending = false
            }

            Token.Close -> {
                if (functionBrackets.isNotEmpty()) functionBrackets.removeAt(functionBrackets.lastIndex)
                functionPending = false
            }

            else -> functionPending = false
        }
    }

    private fun isSeparatorComma(c: Char): Boolean =
        c == ',' && argumentSeparator == ',' && functionBrackets.lastOrNull() == true

    private fun symbol(text: String, at: Int): Pair<Token, Int>? {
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
