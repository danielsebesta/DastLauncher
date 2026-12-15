package dev.sebesta.dastlauncher.data.search.match

import dev.sebesta.dastlauncher.data.search.normalize.IndexedName
import dev.sebesta.dastlauncher.data.search.normalize.NameForm

/**
 * Assigns the best tier that text reaches in a name. Tiers T1 to T7 are exact in their letters; [MatchTier.Typo] is
 * the last resort for a name the user half-remembers, and it never ranks above a cleaner match.
 */
internal object NameMatcher {
    private const val MIN_INITIALS_LENGTH = 2
    private const val MIN_WEAK_LENGTH = 3
    private const val LETTERS_IN_ORDER_SPAN_FACTOR = 2

    /** Below this length a typo tolerance finds more wrong names than right ones. */
    private const val MIN_TYPO_LENGTH = 4

    /** From this length one more edit is allowed: a long word carries more letters that can go wrong. */
    private const val TYPO_LENGTH_FOR_TWO_EDITS = 8

    /** A match inside one reading of a name; [spans] are compact indices. */
    private class Hit(
        val tier: MatchTier,
        val word: Int,
        val character: Int,
        val spans: List<IntRange>,
        val distance: Int = 0,
    )

    /** @param isApp whether the item is an app, the only kind that can reach the letters-in-order tier. */
    fun match(query: IndexedName, name: IndexedName, role: FieldRole, fieldIndex: Int, isApp: Boolean): FieldMatch? {
        var best: FieldMatch? = null
        for (queryForm in query.forms) {
            val text = queryForm.compact
            if (text.isEmpty()) continue
            for ((formIndex, form) in name.forms.withIndex()) {
                val hit = if (role == FieldRole.Package) packageName(text, form) else bestTier(text, form, isApp)
                if (hit == null) continue
                val ranges = if (formIndex == 0) rangesOf(form, hit.spans) else emptyList()
                val found = FieldMatch(hit.tier, role, fieldIndex, hit.word, hit.character, ranges, hit.distance)
                if (best == null || found.isBetterThan(best)) best = found
            }
        }
        return best
    }

    private fun packageName(text: String, form: NameForm): Hit? =
        if (text.length >= MIN_WEAK_LENGTH && form.compact.startsWith(text)) {
            Hit(MatchTier.PackageName, 0, 0, emptyList())
        } else {
            null
        }

    private fun bestTier(text: String, form: NameForm, isApp: Boolean): Hit? {
        val name = form.compact
        return when {
            name == text -> Hit(MatchTier.Exact, 0, 0, listOf(name.indices))

            name.startsWith(text) -> Hit(MatchTier.Prefix, 0, 0, listOf(text.indices))

            else ->
                wordStart(text, form)
                    ?: initials(text, form)
                    ?: substring(text, form)
                    ?: (if (isApp) lettersInOrder(text, form) else null)
                    ?: typo(text, form)
        }
    }

    /**
     * A name that the text nearly spells: within one edit from four letters, two from eight. The whole name and each
     * word are compared, so "gogle" finds Google and "chrom" finds Google Chrome.
     */
    private fun typo(text: String, form: NameForm): Hit? {
        val tolerance = when {
            text.length < MIN_TYPO_LENGTH -> return null
            text.length >= TYPO_LENGTH_FOR_TWO_EDITS -> 2
            else -> 1
        }
        val name = form.compact
        val editDistance = { from: Int, length: Int ->
            OptimalStringAlignment.distance(text, name, from, length, tolerance)
        }
        var best: Hit? = null
        if (name.length - text.length in -tolerance..tolerance) {
            val distance = editDistance(0, name.length)
            if (distance <= tolerance) best = Hit(MatchTier.Typo, 0, 0, listOf(name.indices), distance)
        }
        for (word in 0 until form.wordCount) {
            val start = form.wordStartAt(word)
            val end = if (word + 1 < form.wordCount) form.wordStartAt(word + 1) else name.length
            val length = minOf(end - start, text.length + tolerance)
            val distance = if (length <= 0) tolerance + 1 else editDistance(start, length)
            if (distance <= tolerance && (best == null || distance < best.distance)) {
                best = Hit(MatchTier.Typo, word, start, listOf(start until start + length), distance)
            }
        }
        return best
    }

    private fun wordStart(text: String, form: NameForm): Hit? {
        for (word in 1 until form.wordCount) {
            val start = form.wordStartAt(word)
            if (form.compact.startsWith(text, start)) {
                return Hit(MatchTier.WordStart, word, start, listOf(start until start + text.length))
            }
        }
        return null
    }

    private fun initials(text: String, form: NameForm): Hit? {
        if (text.length < MIN_INITIALS_LENGTH) return null
        for (first in 0 until form.wordCount) {
            val spans = ArrayList<IntRange>()
            if (consumeInitials(text, form, first, 0, spans)) {
                return Hit(MatchTier.Initials, first, form.wordStartAt(first), spans)
            }
        }
        return null
    }

    private fun consumeInitials(
        text: String,
        form: NameForm,
        word: Int,
        from: Int,
        spans: MutableList<IntRange>,
    ): Boolean {
        if (from == text.length) return true
        if (word >= form.wordCount) return false
        val start = form.wordStartAt(word)
        for (option in form.initialsAt(word)) {
            if (!text.startsWith(option, from)) continue
            spans += start until start + option.length
            if (consumeInitials(text, form, word + 1, from + option.length, spans)) return true
            spans.removeAt(spans.lastIndex)
        }
        return false
    }

    private fun substring(text: String, form: NameForm): Hit? {
        if (text.length < MIN_WEAK_LENGTH) return null
        val at = form.compact.indexOf(text)
        if (at < 0) return null
        return Hit(MatchTier.Substring, form.wordIndexAt(at), at, listOf(at until at + text.length))
    }

    private fun lettersInOrder(text: String, form: NameForm): Hit? {
        val name = form.compact
        if (text.length < MIN_WEAK_LENGTH || name.isEmpty() || name[0] != text[0]) return null
        val spans = ArrayList<IntRange>(text.length)
        spans += 0..0
        var last = 0
        for (i in 1 until text.length) {
            last = name.indexOf(text[i], last + 1)
            if (last < 0) return null
            spans += last..last
        }
        if (last + 1 > LETTERS_IN_ORDER_SPAN_FACTOR * text.length) return null
        return Hit(MatchTier.LettersInOrder, 0, 0, spans)
    }

    private fun rangesOf(form: NameForm, spans: List<IntRange>): List<MatchRange> {
        if (!form.hasSourceOffsets) return emptyList()
        val ranges = ArrayList<MatchRange>(spans.size)
        for (span in spans) {
            if (span.isEmpty()) continue
            val range = MatchRange(form.sourceStartAt(span.first), form.sourceEndAt(span.last))
            val previous = ranges.lastOrNull()
            if (previous != null && previous.end >= range.start) {
                ranges[ranges.lastIndex] = MatchRange(previous.start, maxOf(previous.end, range.end))
            } else {
                ranges += range
            }
        }
        return ranges
    }

    private fun FieldMatch.isBetterThan(other: FieldMatch): Boolean = when {
        tier != other.tier -> tier < other.tier
        distance != other.distance -> distance < other.distance
        word != other.word -> word < other.word
        else -> character < other.character
    }
}
