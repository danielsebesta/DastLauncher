package dev.sebesta.dastlauncher.core.datastore

internal object RegexBraceScanner {
    private val constructors = listOf("Regex(", "Pattern.compile(")
    private const val CONVERSION = ".toRegex("
    private const val NAMED_ESCAPES = "pPxN"

    fun problems(sources: Map<String, String>): List<String> = sources.flatMap { (path, text) ->
        patternsOf(text).filter(::hasLooseBrace).map { pattern -> "$path: $pattern" }
    }

    fun patternsOf(text: String): List<String> = joined(text, KotlinLiterals(text).all())
        .filter { parts -> isPattern(text, parts.first().start, parts.last().end) }
        .map { parts -> parts.joinToString("") { it.value } }

    private fun joined(text: String, literals: List<KotlinLiterals.Literal>): List<List<KotlinLiterals.Literal>> =
        literals.fold(emptyList()) { chains, literal ->
            val previous = chains.lastOrNull()
            val glue = previous?.let { text.substring(it.last().end, literal.start).trim() }
            if (previous != null && glue == "+") {
                chains.dropLast(1) + listOf(previous + literal)
            } else {
                chains + listOf(listOf(literal))
            }
        }

    private fun isPattern(text: String, start: Int, end: Int): Boolean {
        val before = text.substring(maxOf(0, start - LOOK_BEHIND), start).trimEnd()
        return constructors.any(before::endsWith) || text.startsWith(CONVERSION, end)
    }

    fun hasLooseBrace(pattern: String): Boolean {
        var index = 0
        var inClass = false
        while (index < pattern.length) {
            val next = when (pattern[index]) {
                '\\' -> afterEscape(pattern, index)
                '[' -> index.also { inClass = true }
                ']' -> index.also { inClass = false }
                '{', '}' -> if (inClass) index else quantifierEnd(pattern, index) ?: return true
                else -> index
            }
            index = next + 1
        }
        return false
    }

    private fun afterEscape(pattern: String, index: Int): Int {
        val named = pattern.getOrNull(index + 1)?.let { it in NAMED_ESCAPES } == true
        val end = if (named && pattern.getOrNull(index + 2) == '{') pattern.indexOf('}', index) else -1
        return if (end < 0) index + 1 else end
    }

    private fun quantifierEnd(pattern: String, index: Int): Int? {
        val end = pattern.indexOf('}', index + 1)
        val body = if (end < 0 || pattern[index] == '}') "" else pattern.substring(index + 1, end)
        return end.takeIf { body.firstOrNull()?.isDigit() == true && body.all { it.isDigit() || it == ',' } }
    }

    private const val LOOK_BEHIND = 200
}
