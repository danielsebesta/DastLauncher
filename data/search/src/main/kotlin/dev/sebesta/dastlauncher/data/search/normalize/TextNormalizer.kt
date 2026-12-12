package dev.sebesta.dastlauncher.data.search.normalize

import java.text.Normalizer

/**
 * Normalises names when they are indexed and the typed text on every keystroke, by the same rules: case, accents and
 * separators are ignored (rules 13 to 15), word boundaries are remembered before separators are dropped (rule 16),
 * and names in other scripts are indexed a second time transliterated to Latin (rule 17).
 */
class TextNormalizer(private val transliterator: LatinTransliterator? = null) {
    fun index(text: String): IndexedName {
        val written = buildForm(text, trackSource = true)
        val forms = ArrayList<NameForm>(2)
        forms += written
        val latin = if (transliterator != null && hasNonLatinLetter(text)) transliterate(text) else null
        if (latin != null) {
            val form = buildForm(latin, trackSource = false)
            if (form.compact.isNotEmpty() && form.compact != written.compact) forms += form
        }
        return IndexedName(text, forms)
    }

    private fun transliterate(text: String): String? = try {
        transliterator?.toLatin(text)
    } catch (_: IllegalArgumentException) {
        null
    }

    private fun buildForm(text: String, trackSource: Boolean): NameForm {
        val compact = StringBuilder(text.length)
        val sourceStarts = if (trackSource) IntList() else null
        val sourceEnds = if (trackSource) IntList() else null
        val wordStarts = IntList()
        var previous = CharClass.Separator
        var i = 0
        while (i < text.length) {
            val cp = text.codePointAt(i)
            val length = Character.charCount(cp)
            if (isMark(cp)) {
                sourceEnds?.setLast(i + length)
                i += length
                continue
            }
            val folded = fold(cp)
            val current = if (folded.isEmpty()) CharClass.Separator else classOf(cp)
            if (current != CharClass.Separator) {
                if (startsWord(previous, current, nextClass(text, i + length), compact.isEmpty())) {
                    wordStarts.add(compact.length)
                }
                for (ch in folded) {
                    compact.append(ch)
                    sourceStarts?.add(i)
                    sourceEnds?.add(i + length)
                }
            }
            previous = current
            i += length
        }
        val value = compact.toString()
        val starts = wordStarts.toArray()
        return NameForm(
            compact = value,
            wordStarts = starts,
            initials = initialsOf(value, starts),
            sourceStarts = sourceStarts?.toArray() ?: IntArray(0),
            sourceEnds = sourceEnds?.toArray() ?: IntArray(0),
        )
    }

    private fun startsWord(previous: CharClass, current: CharClass, next: CharClass, first: Boolean): Boolean = when {
        first || previous == CharClass.Separator -> true
        (previous == CharClass.Digit) != (current == CharClass.Digit) -> true
        previous == CharClass.Lower && current == CharClass.Upper -> true
        previous == CharClass.Upper && current == CharClass.Upper && next == CharClass.Lower -> true
        else -> false
    }

    private fun nextClass(text: String, from: Int): CharClass {
        var i = from
        while (i < text.length) {
            val cp = text.codePointAt(i)
            if (!isMark(cp)) return classOf(cp)
            i += Character.charCount(cp)
        }
        return CharClass.Separator
    }

    private fun initialsOf(compact: String, wordStarts: IntArray): Array<Array<String>> =
        Array(wordStarts.size) { word ->
            val start = wordStarts[word]
            val end = if (word + 1 < wordStarts.size) wordStarts[word + 1] else compact.length
            val first = compact[start].toString()
            // Czech "ch" is one letter: a word starting with it offers both "c" and "ch".
            if (first == "c" && start + 1 < end && compact[start + 1] == 'h') arrayOf(first, "ch") else arrayOf(first)
        }

    private fun hasNonLatinLetter(text: String): Boolean {
        var i = 0
        while (i < text.length) {
            val cp = text.codePointAt(i)
            if (Character.isLetter(cp) && Character.UnicodeScript.of(cp) != Character.UnicodeScript.LATIN) return true
            i += Character.charCount(cp)
        }
        return false
    }

    private enum class CharClass { Separator, Digit, Lower, Upper, Caseless }

    private fun classOf(cp: Int): CharClass = when {
        Character.isDigit(cp) -> CharClass.Digit
        Character.isUpperCase(cp) || Character.isTitleCase(cp) -> CharClass.Upper
        Character.isLowerCase(cp) -> CharClass.Lower
        Character.isLetter(cp) -> CharClass.Caseless
        else -> CharClass.Separator
    }

    private fun isMark(cp: Int): Boolean = when (Character.getType(cp).toByte()) {
        Character.NON_SPACING_MARK, Character.COMBINING_SPACING_MARK, Character.ENCLOSING_MARK -> true
        else -> false
    }

    /** The compact characters one code point contributes: lower case, accents removed, nothing for symbols. */
    private fun fold(cp: Int): String {
        val lower = Character.toLowerCase(cp)
        specialLetters[lower]?.let { return it }
        if (lower < ASCII_LIMIT) return if (Character.isLetterOrDigit(lower)) lower.toChar().toString() else ""
        val decomposed = Normalizer.normalize(String(Character.toChars(lower)), Normalizer.Form.NFD)
        val result = StringBuilder(decomposed.length)
        var i = 0
        while (i < decomposed.length) {
            val part = decomposed.codePointAt(i)
            if (!isMark(part) && Character.isLetterOrDigit(part)) result.appendCodePoint(Character.toLowerCase(part))
            i += Character.charCount(part)
        }
        return result.toString()
    }

    private companion object {
        const val ASCII_LIMIT = 128

        // Letters that do not decompose into a base letter and an accent (rule 14).
        val specialLetters: Map<Int, String> = mapOf(
            'ß'.code to "ss",
            'ø'.code to "o",
            'ł'.code to "l",
            'đ'.code to "d",
            'æ'.code to "ae",
            'œ'.code to "oe",
            'ı'.code to "i",
        )
    }
}
