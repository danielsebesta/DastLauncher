package dev.sebesta.dastlauncher.feature.settings.search

import dev.sebesta.dastlauncher.feature.settings.path
import java.text.Normalizer
import java.util.Locale

/**
 * Finds settings on the device, ignoring case and accents. Every word typed must start a word of the setting: its
 * title, summary, values, synonyms or page path. Settings whose title matches come first, the rest keep page order.
 */
internal object SettingsSearch {
    private val wordSeparators = Regex("[^\\p{L}\\p{N}]+")

    fun search(query: String, strings: SettingsStrings): List<SearchableSetting> {
        val wanted = words(query)
        if (wanted.isEmpty()) return emptyList()
        val matches = SearchableSetting.entries.mapNotNull { entry ->
            val title = strings.wordsOf(listOf(entry.title))
            when {
                wanted.foundIn(title) -> entry to true
                wanted.foundIn(title + strings.wordsOf(entry.otherTexts())) -> entry to false
                else -> null
            }
        }
        return matches.sortedByDescending { (_, inTitle) -> inTitle }.map { (entry, _) -> entry }
    }

    private fun SearchableSetting.otherTexts(): List<Int> = details + listOfNotNull(synonyms) + page.path()

    private fun SettingsStrings.wordsOf(ids: List<Int>): List<String> = ids.flatMap { id -> texts(id) }.flatMap(::words)

    private fun List<String>.foundIn(haystack: List<String>): Boolean =
        all { wanted -> haystack.any { word -> word.startsWith(wanted) } }

    private fun words(text: String): List<String> {
        val decomposed = Normalizer.normalize(text, Normalizer.Form.NFKD)
        val plain = decomposed.filterNot { it.category == CharCategory.NON_SPACING_MARK }.lowercase(Locale.ROOT)
        return plain.split(wordSeparators).filter { it.isNotEmpty() }
    }
}
