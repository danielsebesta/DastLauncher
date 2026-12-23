package dev.sebesta.dastlauncher.core.datastore

internal class KotlinLiterals(private val text: String) {
    class Literal(val start: Int, val end: Int, val value: String)

    fun all(): List<Literal> {
        val literals = mutableListOf<Literal>()
        var index = 0
        while (index < text.length) {
            index = when {
                text.startsWith("//", index) -> endOf("\n", index)
                text.startsWith("/*", index) -> endOf("*/", index)
                text[index] == '\'' -> endOfCharacter(index)
                text[index] == '"' -> read(index).also(literals::add).end
                else -> index + 1
            }
        }
        return literals
    }

    private fun endOf(mark: String, from: Int): Int {
        val found = text.indexOf(mark, from)
        return if (found < 0) text.length else found + mark.length
    }

    private fun endOfCharacter(start: Int): Int {
        val first = if (text.getOrNull(start + 1) == '\\') start + 2 else start + 1
        return endOf("'", first + 1)
    }

    private fun read(start: Int): Literal {
        val raw = text.startsWith(RAW_QUOTE, start)
        val quote = if (raw) RAW_QUOTE else "\""
        val value = StringBuilder()
        var index = start + quote.length
        while (index < text.length && !closes(quote, index)) {
            val next = when {
                text.startsWith("\${", index) -> endOfTemplate(index + 2)
                !raw && text[index] == '\\' -> index + 2
                else -> index + 1
            }
            value.append(shown(text.substring(index, minOf(next, text.length)), raw))
            index = next
        }
        return Literal(start, minOf(index + quote.length, text.length), value.toString())
    }

    private fun closes(quote: String, index: Int): Boolean =
        text.startsWith(quote, index) && (quote.length == 1 || text.getOrNull(index + quote.length) != '"')

    private fun shown(part: String, raw: Boolean): String = when {
        part.startsWith("\${") -> ""
        !raw && part == "\\\\" -> "\\"
        else -> part
    }

    private fun endOfTemplate(from: Int): Int {
        var depth = 1
        var index = from
        while (index < text.length && depth > 0) {
            when (text[index]) {
                '"' -> index = read(index).end - 1
                '{' -> depth++
                '}' -> depth--
            }
            index++
        }
        return index
    }

    private companion object {
        const val RAW_QUOTE = "\"\"\""
    }
}
