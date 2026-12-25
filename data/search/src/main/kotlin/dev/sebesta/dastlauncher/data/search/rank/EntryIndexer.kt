package dev.sebesta.dastlauncher.data.search.rank

import dev.sebesta.dastlauncher.data.search.HiddenLevel
import dev.sebesta.dastlauncher.data.search.SearchEntry
import dev.sebesta.dastlauncher.data.search.normalize.TextNormalizer

internal class EntryIndexer(
    private val normalizer: TextNormalizer,
    private val collation: Comparator<String>,
) {
    private var indexedFrom: List<SearchEntry>? = null
    private var indexed: List<IndexedEntry> = emptyList()

    @Synchronized
    fun index(list: List<SearchEntry>): List<IndexedEntry> {
        if (list === indexedFrom) return indexed
        val previous = indexed.associateBy { fingerprint(it.entry) }
        val kept = list.filter { it.hidden != HiddenLevel.Never }.distinctBy { it.id }
        val entries = kept.map { entry ->
            previous[fingerprint(entry)]?.of(entry) ?: IndexedEntry(entry, normalizer)
        }
        val sameNames = kept.size == indexed.size && kept.all { fingerprint(it) in previous }
        indexed = if (sameNames) entries else entries.inAlphabeticalOrder()
        indexedFrom = list
        return indexed
    }

    private fun List<IndexedEntry>.inAlphabeticalOrder(): List<IndexedEntry> {
        var position = -1
        var last: String? = null
        return sortedWith { a, b -> collation.compare(a.entry.title, b.entry.title) }.map { entry ->
            val title = entry.entry.title
            if (last.let { it == null || collation.compare(it, title) != 0 }) position++
            last = title
            entry.at(position)
        }
    }

    private fun fingerprint(entry: SearchEntry): List<Any?> =
        listOf(entry.source, entry.id, entry.profile, entry.title, entry.fields)
}
