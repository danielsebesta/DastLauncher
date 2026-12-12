package dev.sebesta.dastlauncher.data.search.tools

/** The words of the calculator: its function and constant names, and the standalone boolean words (rule 45). */
internal class NameScanner {
    fun scan(word: String, into: MutableList<Token>): Boolean {
        // The boolean words stand alone, so "note" or "orange" are not words of the calculator at all.
        when (word) {
            "and" -> into += Token.And
            "or" -> into += Token.Or
            "not" -> into += Token.Not
            "true" -> into += Token.BooleanLiteral(true)
            "false" -> into += Token.BooleanLiteral(false)
            else -> return splitName(word, into)
        }
        return true
    }

    private fun splitName(word: String, into: MutableList<Token>): Boolean {
        var rest = word
        while (rest.isNotEmpty()) {
            val name = NAMES.firstOrNull { rest.startsWith(it) } ?: return false
            into += if (name in FUNCTIONS) Token.Function(name) else Token.Constant(if (name == "π") "pi" else name)
            rest = rest.substring(name.length)
        }
        return true
    }

    private companion object {
        val FUNCTIONS = setOf(
            "sqrt", "abs", "ln", "log", "sin", "cos", "tan", "asin", "acos", "atan",
            "max", "min", "round", "floor", "ceil", "ceiling",
        )
        val CONSTANTS = setOf("pi", "π", "e")

        // Longest first, so that "asin" is not read as the end of another name and "ceiling" wins over "ceil".
        val NAMES = (FUNCTIONS + CONSTANTS).sortedByDescending { it.length }
    }
}

internal fun letterRunEnd(text: String, from: Int): Int {
    var end = from
    while (end < text.length && text[end].isLetter()) end++
    return end
}
