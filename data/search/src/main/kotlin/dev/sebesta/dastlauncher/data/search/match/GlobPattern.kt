package dev.sebesta.dastlauncher.data.search.match

import dev.sebesta.dastlauncher.data.search.normalize.TextNormalizer

/**
 * A basic glob the user typed on purpose: `*` stands for any run of characters, `?` for exactly one, and a
 * backslash escapes either. Matching is anchored fnmatch-style against the whole compact name, so `g*il` finds
 * Gmail and `*mail` finds it too, while `mail` alone keeps its usual tiers.
 *
 * The matcher is segment-based, never a regex: the pattern is split on `*` into literal segments (with `?`
 * inside), the first must be a prefix, the last a suffix, and the middle ones are found in order. There is no
 * backtracking search, so a pattern full of stars cannot make a keystroke hang; the worst case is a short scan
 * per segment over a short name.
 */
internal class GlobPattern private constructor(
    /** Literal segments between stars; a segment may contain [ANY_ONE]. Empty when the pattern is only stars. */
    private val segments: List<String>,
    private val anchoredStart: Boolean,
    private val anchoredEnd: Boolean,
) {
    private val isWholeName = anchoredStart && anchoredEnd && segments.size == 1

    /** The compact spans the literal segments cover in [name], or null when the pattern does not match. */
    fun match(name: String): List<IntRange>? =
        if (segments.isEmpty()) emptyList<IntRange>().takeIf { name.isEmpty() } else matchSegments(name)

    private fun matchSegments(name: String): List<IntRange>? {
        // Anchored at both ends with no star between: the one segment must be the whole name.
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

    /** Where [segment] sits in [name]: pinned to the start or the end when the pattern is anchored there. */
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

    /** Reads the typed text left to right into literal segments split on unescaped stars. */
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
            // Consecutive stars and stars at the edges leave empty segments; they carry no constraint.
            val kept = segments.filter { it.isNotEmpty() }
            return when {
                kept.isEmpty() -> null

                // Only `?` wildcards: one anchored segment, matched against the whole name.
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

        /** Normalises a run of plain characters at once, so word rules see the same text as a name. */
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

        /** An escaped star or question mark: compact names never carry one, so it can never match. */
        private const val NEVER = '\u0001'

        /** The characters a glob reads specially; a backslash may escape any of them. */
        private const val SPECIAL = "*?\\"

        /**
         * Parses [text] as a glob, or answers null when it carries no unescaped `*` or `?`, or no letter at all.
         * A pattern without a letter is arithmetic or punctuation (`2*3` belongs to the calculator), never a glob.
         * Literal runs are normalised by the same rules as names, so case, accents and separators are ignored.
         */
        fun parse(text: String, normalizer: TextNormalizer): GlobPattern? {
            val wildcard = text.any { it == '*' || it == '?' }
            return if (wildcard && text.any { it.isLetter() }) Parser(text, normalizer).parse() else null
        }
    }
}
