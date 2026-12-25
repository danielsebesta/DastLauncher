package dev.sebesta.dastlauncher.data.search.support

import dev.sebesta.dastlauncher.data.search.EntryResult
import dev.sebesta.dastlauncher.data.search.SearchEntry
import dev.sebesta.dastlauncher.data.search.SearchProvider
import dev.sebesta.dastlauncher.data.search.SearchQuery
import dev.sebesta.dastlauncher.data.search.SearchResult
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.match.FieldMatch
import dev.sebesta.dastlauncher.data.search.match.FieldRole
import dev.sebesta.dastlauncher.data.search.match.MatchTier
import dev.sebesta.dastlauncher.data.search.provider.EntrySearchProvider
import dev.sebesta.dastlauncher.data.search.provider.ProfileAccess
import dev.sebesta.dastlauncher.data.search.rank.EntryIndexer
import dev.sebesta.dastlauncher.data.usage.InMemoryUsageStore
import dev.sebesta.dastlauncher.data.usage.UsageStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import java.text.Collator

class FakeAppProvider(
    apps: List<TestApp> = emptyList(),
    usage: UsageStore = InMemoryUsageStore(),
    profileAccess: ProfileAccess = ProfileAccess.Unrestricted,
    source: SearchSource = SearchSource.Apps,
) : SearchProvider {
    val entries = MutableStateFlow(apps.map { it.toEntry(source) })

    private val delegate = EntrySearchProvider(
        source,
        entries,
        usage,
        EntryIndexer(withTransliteration, Collator.getInstance(czech)::compare),
        profileAccess,
        Dispatchers.Unconfined,
    )

    override val source: SearchSource get() = delegate.source

    override fun search(query: SearchQuery): Flow<List<SearchResult>> = delegate.search(query)

    override suspend fun warmUp() = delegate.warmUp()
}

class ScriptedProvider(
    override val source: SearchSource,
    private val script: suspend kotlinx.coroutines.flow.FlowCollector<List<SearchResult>>.(SearchQuery) -> Unit,
) : SearchProvider {
    override fun search(query: SearchQuery): Flow<List<SearchResult>> = flow { script(query) }
}

fun entryResult(
    source: SearchSource,
    title: String,
    tier: MatchTier = MatchTier.Prefix,
    id: String = title,
): EntryResult = EntryResult(
    SearchEntry(source, id, title),
    FieldMatch(tier, FieldRole.Shown, 0, 0, 0, emptyList()),
    usage = 0.0,
)

fun answerAfter(source: SearchSource, delayMillis: Long, vararg titles: String) = ScriptedProvider(source) {
    delay(delayMillis)
    emit(titles.map { entryResult(source, it) })
}
