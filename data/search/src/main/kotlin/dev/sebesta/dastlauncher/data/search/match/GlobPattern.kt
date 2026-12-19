package dev.sebesta.dastlauncher.data.search.match

import dev.sebesta.dastlauncher.data.search.normalize.TextNormalizer

internal class GlobPattern private constructor(
    private val segments: List<String>,
    private val anchoredStart: Boolean,
    private val anchoredEnd: Boolean,
) {
    private val isWholeName = anchoredStart && anchoredEnd && segments.size == 1

    fun match(name: String): List<IntRange>? =
        if (segments.isEmpty()) emptyList<IntRange>().takeIf { name.isEmpty() } else matchSegments(name)

    private fun matchSegments(name: String): List<IntRange>? {
        if (isWholeName && name.length != segments[0].length) return null
        val spans = ArrayList<IntRange>(segments.size)
        var from = 0
        for ((index, segment) in segments.withIndex()) {
            val at = locate(name, segment, index, from) ?: return null
            if (segment.isNotEmpty()) spans += at until at + segment.length
            from = at + segment.length
        }
        return spans
    }

    private fun locate(name: String, segment: String, index: Int, from: Int): Int? = when {
        index == 0 && anchoredStart -> 0.takeIf { matchesAt(name, segment, 0) }

        index == segments.lastIndex && anchoredEnd ->
            (name.length - segment.length).takeIf { it >= from && matchesAt(name, segment, it) }

        else -> findSegment(name, segment, from)
    }

    private fun findSegment(name: String, segment: String, from: Int): Int? {
        var at = from
        while (at + segment.length <= name.length) {
            if (matchesAt(name, segment, at)) return at
            at++
        }
        return null
    }

    private fun matchesAt(name: String, segment: String, at: Int): Boolean {
        if (at < 0 || at + segment.length > name.length) return false
        for (i in segment.indices) {
            val expected = segment[i]
            if (expected != ANY_ONE && expected != name[at + i]) return false
        }
        return true
    }

    private class Parser(private val text: String, private val normalizer: TextNormalizer) {
        private val segments = ArrayList<String>()
        private val literal = StringBuilder()
        private var anchoredStart = true
        private var anchoredEnd = true
        private var sawStar = false
        private var i = 0

        fun parse(): GlobPattern? {
            while (i < text.length) {
                when (text[i]) {
                    '\\' -> escape()
                    '*' -> star()
                    '?' -> question()
                    else -> plainRun()
                }
            }
            flushSegment()
            val kept = segments.filter { it.isNotEmpty() }
            return when {
                kept.isEmpty() -> null
                !sawStar -> GlobPattern(kept, anchoredStart = true, anchoredEnd = true)
                else -> GlobPattern(kept, anchoredStart, anchoredEnd)
            }
        }

        private fun flushSegment() {
            segments += literal.toString()
            literal.clear()
        }

        private fun escape() {
            if (i + 1 < text.length && text[i + 1] in SPECIAL) {
                literal.append(NEVER)
                i += 2
            } else {
                i++
            }
        }

        private fun star() {
            if (segments.isEmpty() && literal.isEmpty()) anchoredStart = false
            flushSegment()
            sawStar = true
            anchoredEnd = false
            i++
        }

        private fun question() {
            literal.append(ANY_ONE)
            anchoredEnd = true
            i++
        }

        private fun plainRun() {
            var j = i
            while (j < text.length && text[j] !in SPECIAL) j++
            literal.append(normalizer.index(text.substring(i, j)).compact)
            anchoredEnd = true
            i = j
        }
    }

    companion object {
        private const val ANY_ONE = '\u0000'

        private const val NEVER = '\u0001'

        private const val SPECIAL = "*?\\"

        fun parse(text: String, normalizer: TextNormalizer): GlobPattern? {
            val wildcard = text.any { it == '*' || it == '?' }
            return if (wildcard && text.any { it.isLetter() }) Parser(text, normalizer).parse() else null
        }
    }
}
