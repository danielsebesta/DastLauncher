package dev.sebesta.dastlauncher.core.datastore

internal object RegexBraceScanner {
    private val calls = listOf("Regex(", "Pattern.compile(")
    private const val RAW_QUOTE = "\"\"\""
    private const val NAMED_ESCAPES = "pPxN"

    fun problems(sources: Map<String, String>): List<String> = sources.flatMap { (path, text) ->
        patternsOf(text).filter(::hasLooseBrace).map { pattern -> "$path: $pattern" }
    }

    fun patternsOf(text: String): List<String> = calls.flatMap { call ->
        generateSequence(text.indexOf(call)) { text.indexOf(call, it + 1) }
            .takeWhile { it >= 0 }
            .mapNotNull { start -> literalAt(text, start + call.length) }
    }

    private fun literalAt(text: String, from: Int): String? {
        val start = (from until text.length).firstOrNull { !text[it].isWhitespace() } ?: return null
        if (text.startsWith(RAW_QUOTE, start)) {
            val end = text.indexOf(RAW_QUOTE, start + RAW_QUOTE.length)
            return if (end < 0) null else text.substring(start + RAW_QUOTE.length, end)
        }
        if (text[start] != '"') return null
        var end = start + 1
        while (end < text.length && text[end] != '"') end += if (text[end] == '\\') 2 else 1
        return text.substring(start + 1, end).replace("\\\\", "\\")
    }

    fun hasLooseBrace(pattern: String): Boolean {
        var index = 0
        var inClass = false
        while (index < pattern.length) {
            val char = pattern[index]
            when {
                char == '\\' -> index = afterEscape(pattern, index)
                pattern.startsWith("\${", index) -> index = pattern.indexOf('}', index)
                char == '[' -> inClass = true
                char == ']' -> inClass = false
                inClass -> Unit
                char == '}' -> return true
                char == '{' -> index = quantifierEnd(pattern, index) ?: return true
            }
            index++
        }
        return false
    }

    private fun afterEscape(pattern: String, index: Int): Int {
        val named = pattern.getOrNull(index + 1)?.let { it in NAMED_ESCAPES } == true
        return if (named && pattern.getOrNull(index + 2) == '{') pattern.indexOf('}', index) else index + 1
    }

    private fun quantifierEnd(pattern: String, index: Int): Int? {
        val end = pattern.indexOf('}', index)
        val body = if (end < 0) "" else pattern.substring(index + 1, end)
        return end.takeIf { body.firstOrNull()?.isDigit() == true && body.all { it.isDigit() || it == ',' } }
    }
}
