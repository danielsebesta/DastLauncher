package dev.sebesta.dastlauncher.data.search.provider

import dev.sebesta.dastlauncher.data.search.HiddenLevel
import dev.sebesta.dastlauncher.data.search.SearchEntry
import dev.sebesta.dastlauncher.data.search.SearchProvider
import dev.sebesta.dastlauncher.data.search.SearchQuery
import dev.sebesta.dastlauncher.data.search.SearchResult
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.match.FieldMatch
import dev.sebesta.dastlauncher.data.search.normalize.TextNormalizer
import dev.sebesta.dastlauncher.data.search.rank.EntryMatcher
import dev.sebesta.dastlauncher.data.search.rank.EntryRanker
import dev.sebesta.dastlauncher.data.search.rank.IndexedEntry
import dev.sebesta.dastlauncher.data.usage.UsageStore
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

/**
 * Matches and ranks a list of [SearchEntry] that a source supplies as a flow. Names are normalised when the list
 * changes, not per keystroke. Entries hidden as [HiddenLevel.Never] and entries of inaccessible profiles are never
 * found.
 *
 * Scanning and ranking run on [dispatcher], off the main thread: a keystroke over hundreds of names, with the typo
 * tolerance of the last tier, must not hold up the frame that shows the rows.
 */
internal class EntrySearchProvider(
    override val source: SearchSource,
    entries: Flow<List<SearchEntry>>,
    private val usage: UsageStore,
    private val normalizer: TextNormalizer,
    private val ranker: EntryRanker,
    private val profileAccess: ProfileAccess = ProfileAccess.Unrestricted,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default,
) : SearchProvider {
    private var indexedFrom: List<SearchEntry>? = null
    private var indexed: List<IndexedEntry> = emptyList()
    private val index: Flow<List<IndexedEntry>> = entries.map(::indexOnce)

    @Synchronized
    private fun indexOnce(list: List<SearchEntry>): List<IndexedEntry> {
        if (list !== indexedFrom) {
            // Incremental: an entry whose searchable texts are unchanged keeps its normalised forms, so a
            // one-app change no longer re-normalises hundreds of names. The entry itself is always the new
            // instance, so boosted, hidden and availability stay current.
            val previous = indexed.associateBy { fingerprint(it.entry) }
            indexed = list.filter { it.hidden != HiddenLevel.Never }.map { entry ->
                previous[fingerprint(entry)]?.let { IndexedEntry(entry, it) } ?: IndexedEntry(entry, normalizer)
            }
            indexedFrom = list
        }
        return indexed
    }

    private fun fingerprint(entry: SearchEntry): List<Any?> =
        listOf(entry.source, entry.id, entry.profile, entry.title, entry.fields)

    override fun search(query: SearchQuery): Flow<List<SearchResult>> = flow {
        if (!query.isMatchable) {
            emit(emptyList())
            return@flow
        }
        // The usage snapshot (decode and decay) belongs on the scanning dispatcher too, not on the
        // caller's thread; taking it inside the flow keeps it there.
        emitAll(
            flow {
                val snapshot = query.usageSnapshot(usage)
                emitAll(
                    combine(index, profileAccess.accessibleProfiles()) { entries, accessible ->
                        val context = currentCoroutineContext()
                        val matches = ArrayList<Pair<IndexedEntry, FieldMatch>>()
                        for ((position, entry) in entries.withIndex()) {
                            // A superseded keystroke stops scanning instead of competing with the new one.
                            if (position % CANCELLATION_CHECK_EVERY == 0) context.ensureActive()
                            if (entry.entry.profile !in accessible) continue
                            EntryMatcher.match(query, entry)?.let { matches += entry to it }
                        }
                        ranker.rank(matches, snapshot)
                    },
                )
            }.flowOn(dispatcher),
        )
    }

    private companion object {
        const val CANCELLATION_CHECK_EVERY = 128
    }
}
