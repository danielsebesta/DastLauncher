package dev.sebesta.dastlauncher.data.icons.resolve

import java.util.Locale

/**
 * Builds at most two uppercase letters for an unknown app's icon from its launcher-visible label.
 *
 * One word: the first two letters after skipping leading non-letters (or one when that is all there is).
 * Two or more words: the first letter of the first two words that contain a letter.
 * Uppercasing uses [locale] so locale-sensitive letters stay correct.
 * Returns "?" when the label has no letter.
 */
internal fun monogramFromDisplayLabel(label: CharSequence, locale: Locale = Locale.getDefault()): String {
    val words = label.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    val letterRuns = words.map { word -> word.filter { it.isLetter() } }.filter { it.isNotEmpty() }
    if (letterRuns.isEmpty()) return FALLBACK
    if (letterRuns.size >= 2) {
        val pair = "${letterRuns[0].first()}${letterRuns[1].first()}"
        return pair.uppercase(locale)
    }
    return letterRuns.single().take(MAX_GRAPHEME_COUNT).uppercase(locale).ifEmpty { FALLBACK }
}

private const val MAX_GRAPHEME_COUNT = 2
private const val FALLBACK = "?"
