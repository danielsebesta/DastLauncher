package dev.sebesta.dastlauncher.data.search.tools

/** Splits an expression into tokens; returns null at the first character that belongs to no token (rule 45). */
internal class Tokenizer(private val numbers: NumberScanner) {
    fun tokenize(text: String): List<Token>? {
        val tokens = ArrayList<Token>()
        var i = 0
        while (i < text.length) {
            val c = text[i]
            when {
                c.isWhitespace() -> i++

                c.isDigit() || ((c == '.' || c == ',') && text.getOrNull(i + 1)?.isDigit() == true) -> {
                    val scanned = numbers.scan(text, i) ?: return null
                    tokens += Token.Number(scanned.value)
                    i = scanned.end
                }

                c.isLetter() -> {
                    val end = letterRunEnd(text, i)
                    if (!splitWord(text.substring(i, end).lowercase(), tokens)) return null
                    i = end
                }

                else -> {
                    tokens += symbol(c) ?: return null
                    i++
                }
            }
        }
        return tokens
    }

    private fun letterRunEnd(text: String, from: Int): Int {
        var end = from
        while (end < text.length && text[end].isLetter()) end++
        return end
    }

    private fun splitWord(word: String, into: MutableList<Token>): Boolean {
        var rest = word
        while (rest.isNotEmpty()) {
            val name = NAMES.firstOrNull { rest.startsWith(it) } ?: return false
            into += if (name in FUNCTIONS) Token.Function(name) else Token.Constant(if (name == "π") "pi" else name)
            rest = rest.substring(name.length)
        }
        return true
    }

    private fun symbol(c: Char): Token? = when (c) {
        '+' -> Token.Operator('+')
        '-', '−', '–' -> Token.Operator('-')
        '*', '×', '·' -> Token.Operator('*')
        '/', '÷' -> Token.Operator('/')
        '^' -> Token.Operator('^')
        '(' -> Token.Open
        ')' -> Token.Close
        '!' -> Token.Factorial
        '%' -> Token.Percent
        else -> null
    }

    private companion object {
        val FUNCTIONS = setOf("sqrt", "abs", "ln", "log", "sin", "cos", "tan", "asin", "acos", "atan")
        val CONSTANTS = setOf("pi", "π", "e")

        // Longest first, so that "asin" is not read as the end of another name.
        val NAMES = (FUNCTIONS + CONSTANTS).sortedByDescending { it.length }
    }
}
