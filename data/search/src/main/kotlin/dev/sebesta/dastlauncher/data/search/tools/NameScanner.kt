package dev.sebesta.dastlauncher.data.search.tools

internal class NameScanner {
    fun scan(word: String, into: MutableList<Token>): Boolean {
        when (word) {
            "and" -> into += Token.And
            "or" -> into += Token.Or
            "not" -> into += Token.Not
            "true" -> into += Token.BooleanLiteral(true)
            "false" -> into += Token.BooleanLiteral(false)
            "xor" -> into += Token.Bitwise(BitwiseOperation.Xor)
            "mod" -> into += Token.Operator('%')
            "of", "z", "ze" -> into += Token.Of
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
            "sqrt", "cbrt", "abs", "ln", "log", "sin", "cos", "tan", "asin", "acos", "atan",
            "max", "min", "round", "floor", "ceil", "ceiling", "rad",
        )
        val CONSTANTS = setOf("pi", "π", "e")

        val NAMES = (FUNCTIONS + CONSTANTS).sortedByDescending { it.length }
    }
}

internal fun letterRunEnd(text: String, from: Int): Int {
    var end = from
    while (end < text.length && text[end].isLetter()) end++
    return end
}
