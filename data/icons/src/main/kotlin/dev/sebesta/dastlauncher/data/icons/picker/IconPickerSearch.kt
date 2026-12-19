package dev.sebesta.dastlauncher.data.icons.picker

import java.text.Normalizer

@Suppress("CyclomaticComplexMethod", "ComplexCondition", "ReturnCount")
object IconPickerSearch {
    private const val EXACT = 0
    private const val NAME_PREFIX = 1
    private const val WORD_PREFIX = 2
    private const val NAME_CONTAINS = 3
    private const val SYNONYM_PREFIX = 4
    private const val SYNONYM_CONTAINS = 5
    private const val GLOB = 6
    private const val NO_MATCH = Int.MAX_VALUE
    private const val PREFERRED_BOOST = 1

    fun search(
        items: List<IconPickerItem>,
        query: String,
        preferredTerms: List<String> = emptyList(),
    ): List<IconPickerItem> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return items
        val preferred = preferredTerms.map(::normalize).filter { it.isNotEmpty() }.toSet()
        val glob = Glob.parse(trimmed)
        val queryWords = normalize(trimmed).split(' ').filter { it.isNotEmpty() }
        if (glob == null && queryWords.isEmpty()) return items
        return items
            .mapIndexedNotNull { index, item ->
                val rank = rankOf(item, queryWords, glob) ?: return@mapIndexedNotNull null
                val boosted = if (rank > EXACT && isPreferred(item, preferred)) {
                    maxOf(EXACT, rank - PREFERRED_BOOST)
                } else {
                    rank
                }
                Ranked(item, boosted, index)
            }
            .sortedWith(compareBy<Ranked> { it.rank }.thenBy { it.index })
            .map { it.item }
    }

    private data class Ranked(val item: IconPickerItem, val rank: Int, val index: Int)

    private fun rankOf(item: IconPickerItem, queryWords: List<String>, glob: Glob?): Int? {
        val name = normalize(item.label)
        val nameWords = name.split(' ').filter { it.isNotEmpty() }
        val synonymWords = item.searchTerms.flatMap { normalize(it).split(' ') }.filter { it.isNotEmpty() }
        if (glob != null) {
            val compactName = nameWords.joinToString("")
            val compactTerms = item.searchTerms.map { normalize(it).replace(" ", "") }
            return if (glob.matches(compactName) || compactTerms.any(glob::matches)) GLOB else null
        }
        var worst = EXACT
        for (word in queryWords) {
            val rank = when {
                name == word || nameWords.any { it == word } -> EXACT
                name.startsWith(word) -> NAME_PREFIX
                nameWords.any { it.startsWith(word) } -> WORD_PREFIX
                name.contains(word) -> NAME_CONTAINS
                synonymWords.any { it == word || it.startsWith(word) } -> SYNONYM_PREFIX
                synonymWords.any { it.contains(word) } -> SYNONYM_CONTAINS
                else -> NO_MATCH
            }
            if (rank == NO_MATCH) return null
            if (rank > worst) worst = rank
        }
        return worst
    }

    private fun isPreferred(item: IconPickerItem, preferred: Set<String>): Boolean {
        if (preferred.isEmpty()) return false
        val words = (listOf(item.label) + item.searchTerms)
            .flatMap { normalize(it).split(' ') }
            .filter { it.isNotEmpty() }
        return words.any { it in preferred }
    }

    internal fun normalize(text: String): String {
        val decomposed = Normalizer.normalize(text.lowercase(), Normalizer.Form.NFD)
        val builder = StringBuilder(decomposed.length)
        var lastWasSpace = true
        for (char in decomposed) {
            when {
                char.category == CharCategory.NON_SPACING_MARK -> Unit

                char.isLetterOrDigit() -> {
                    builder.append(char)
                    lastWasSpace = false
                }

                else -> if (!lastWasSpace) {
                    builder.append(' ')
                    lastWasSpace = true
                }
            }
        }
        return builder.toString().trim()
    }

    private class Glob private constructor(
        private val segments: List<String>,
        private val anchoredStart: Boolean,
        private val anchoredEnd: Boolean,
    ) {
        fun matches(name: String): Boolean {
            if (segments.isEmpty()) return name.isEmpty()
            var from = 0
            for ((index, segment) in segments.withIndex()) {
                val last = index == segments.lastIndex
                val at = when {
                    index == 0 && anchoredStart -> if (matchesAt(name, segment, 0)) 0 else return false

                    last && anchoredEnd -> {
                        val start = name.length - segment.length
                        if (start < from || !matchesAt(name, segment, start)) return false
                        start
                    }

                    else -> findSegment(name, segment, from) ?: return false
                }
                from = at + segment.length
            }
            if (anchoredStart && anchoredEnd && segments.size == 1 && name.length != segments[0].length) {
                return false
            }
            return true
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

        companion object {
            private const val ANY_ONE = '\u0000'

            fun parse(text: String): Glob? {
                if (!text.any { it == '*' || it == '?' }) return null
                if (text.none { it.isLetter() }) return null
                val segments = mutableListOf<String>()
                val literal = StringBuilder()
                var anchoredStart = true
                var anchoredEnd = true
                var sawStar = false
                var i = 0
                while (i < text.length) {
                    when (val char = text[i]) {
                        '*' -> {
                            if (segments.isEmpty() && literal.isEmpty()) anchoredStart = false
                            segments += literal.toString()
                            literal.clear()
                            sawStar = true
                            anchoredEnd = false
                            i++
                        }

                        '?' -> {
                            literal.append(ANY_ONE)
                            anchoredEnd = true
                            i++
                        }

                        else -> {
                            var j = i
                            while (j < text.length && text[j] != '*' && text[j] != '?') j++
                            literal.append(normalize(text.substring(i, j)).replace(" ", ""))
                            anchoredEnd = true
                            i = j
                        }
                    }
                }
                segments += literal.toString()
                val kept = segments.filter { it.isNotEmpty() }
                if (kept.isEmpty()) return null
                if (!sawStar) return Glob(kept, anchoredStart = true, anchoredEnd = true)
                return Glob(kept, anchoredStart, anchoredEnd)
            }
        }
    }
}
