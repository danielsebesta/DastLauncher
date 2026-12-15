package dev.sebesta.dastlauncher.data.search

import dev.sebesta.dastlauncher.data.search.normalize.IndexedName
import dev.sebesta.dastlauncher.data.search.normalize.TextNormalizer

/** The text in the field, normalised once for all providers. */
class SearchQuery(val text: String, normalizer: TextNormalizer) {
    internal val name: IndexedName = normalizer.index(text)

    val compactLength: Int get() = name.compact.length

    /** Whether any name could match: text without a letter or digit matches nothing (rule 15). */
    val isMatchable: Boolean get() = !name.isEmpty

    /** Rule 9. The tools, typed values and web search read the whole text; the others read its compact form. */
    fun isLongEnoughFor(source: SearchSource): Boolean = when (source) {
        SearchSource.Tools, SearchSource.TypedValues, SearchSource.Web -> text.isNotBlank()
        SearchSource.Commands -> text.trimStart().startsWith("/")
        else -> compactLength >= source.minTextLength
    }
}
