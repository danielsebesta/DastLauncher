package dev.sebesta.dastlauncher.data.icons.resolve

import java.util.Locale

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
