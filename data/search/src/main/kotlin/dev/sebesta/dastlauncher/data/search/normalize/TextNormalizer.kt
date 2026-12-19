package dev.sebesta.dastlauncher.data.search.normalize

import java.text.Normalizer

class TextNormalizer(private val transliterator: LatinTransliterator? = null) {
    fun foldText(text: String): String {
        val result = StringBuilder(text.length)
        var previousWasNonLatinLetter = false
        var i = 0
        while (i < text.length) {
            val cp = text.codePointAt(i)
            when {
                isMark(cp) -> if (previousWasNonLatinLetter) result.appendCodePoint(cp)
                Character.isLetter(cp) && keepsMarksOf(cp) -> result.appendCodePoint(Character.toLowerCase(cp))
                Character.isLetterOrDigit(cp) -> result.append(fold(cp))
                else -> result.appendCodePoint(cp)
            }
            if (!isMark(cp)) previousWasNonLatinLetter = Character.isLetter(cp) && keepsMarksOf(cp)
            i += Character.charCount(cp)
        }
        return result.toString()
    }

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
            val end = if (keepsMarksOf(cp)) endOfCluster(text, i + length) else i + length
            val start = compact.length
            val current = append(compact, text, i, end, sourceStarts, sourceEnds)
            val first = start == 0
            if (current != CharClass.Separator && startsWord(previous, current, nextClass(text, end), first)) {
                wordStarts.add(start)
            }
            previous = current
            i = end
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

    private fun append(
        compact: StringBuilder,
        text: String,
        from: Int,
        to: Int,
        sourceStarts: IntList?,
        sourceEnds: IntList?,
    ): CharClass {
        val cp = text.codePointAt(from)
        val reading = if (keepsMarksOf(cp)) composition(text, from, to) else fold(cp)
        var j = 0
        while (j < reading.length) {
            val part = reading.codePointAt(j)
            if (Character.isLetterOrDigit(part) || isMark(part)) {
                compact.appendCodePoint(Character.toLowerCase(part))
                sourceStarts?.add(from)
                sourceEnds?.add(to)
            }
            j += Character.charCount(part)
        }
        return if (reading.isEmpty()) CharClass.Separator else classOf(cp)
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
            if (first == "c" && start + 1 < end && compact[start + 1] == 'h') arrayOf(first, "ch") else arrayOf(first)
        }

    private fun hasNonLatinLetter(text: String): Boolean {
        var i = 0
        while (i < text.length) {
            val cp = text.codePointAt(i)
            if (Character.isLetter(cp) && !isLatin(cp)) return true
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

    private fun fold(cp: Int): String {
        val lower = Character.toLowerCase(cp)
        if (!isLatin(lower)) return if (Character.isLetterOrDigit(lower)) String(Character.toChars(lower)) else ""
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

private fun isLatin(cp: Int): Boolean = Character.UnicodeScript.of(cp) == Character.UnicodeScript.LATIN

private fun keepsMarksOf(cp: Int): Boolean = Character.isLetter(cp) && !isLatin(cp)

private fun isMark(cp: Int): Boolean = when (Character.getType(cp).toByte()) {
    Character.NON_SPACING_MARK, Character.COMBINING_SPACING_MARK, Character.ENCLOSING_MARK -> true
    else -> false
}

private fun endOfCluster(text: String, from: Int): Int {
    var i = from
    while (i < text.length) {
        val cp = text.codePointAt(i)
        if (!isMark(cp)) return i
        i += Character.charCount(cp)
    }
    return text.length
}

private fun composition(text: String, from: Int, to: Int): String =
    if (to - from <= Character.charCount(text.codePointAt(from))) {
        text.substring(from, to)
    } else {
        Normalizer.normalize(text.substring(from, to), Normalizer.Form.NFC)
    }
