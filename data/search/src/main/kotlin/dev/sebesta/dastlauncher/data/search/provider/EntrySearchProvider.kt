package dev.sebesta.dastlauncher.data.search.provider

import dev.sebesta.dastlauncher.data.search.SearchEntry
import dev.sebesta.dastlauncher.data.search.SearchProvider
import dev.sebesta.dastlauncher.data.search.SearchQuery
import dev.sebesta.dastlauncher.data.search.SearchResult
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.match.FieldMatch
import dev.sebesta.dastlauncher.data.search.rank.EntryIndexer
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
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

internal class EntrySearchProvider(
    override val source: SearchSource,
    entries: Flow<List<SearchEntry>>,
    private val usage: UsageStore,
    indexer: EntryIndexer,
    private val profileAccess: ProfileAccess = ProfileAccess.Unrestricted,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default,
) : SearchProvider {
    private val index: Flow<List<IndexedEntry>> = entries.map(indexer::index).distinctUntilChanged { a, b -> a === b }

    override suspend fun warmUp() = withContext(dispatcher) { index.collect {} }

    override fun search(query: SearchQuery): Flow<List<SearchResult>> = flow {
        if (!query.isMatchable) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            flow {
                val snapshot = query.usageSnapshot(usage)
                emitAll(
                    combine(index, profileAccess.accessibleProfiles()) { entries, accessible ->
                        val context = currentCoroutineContext()
                        val matches = ArrayList<Pair<IndexedEntry, FieldMatch>>()
                        for ((position, entry) in entries.withIndex()) {
                            if (position % CANCELLATION_CHECK_EVERY == 0) context.ensureActive()
                            if (entry.entry.profile !in accessible) continue
                            EntryMatcher.match(query, entry)?.let { matches += entry to it }
                        }
                        EntryRanker.rank(matches, snapshot)
                    },
                )
            }.flowOn(dispatcher),
        )
    }

    private companion object {
        const val CANCELLATION_CHECK_EVERY = 128
    }
}
