package dev.sebesta.dastlauncher.data.search.provider

import dev.sebesta.dastlauncher.core.common.DefaultDispatcher
import dev.sebesta.dastlauncher.data.search.SearchEntry
import dev.sebesta.dastlauncher.data.search.SearchProvider
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.normalize.TextNormalizer
import dev.sebesta.dastlauncher.data.search.rank.EntryRanker
import dev.sebesta.dastlauncher.data.usage.UsageStore
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import java.util.Locale
import javax.inject.Inject

/** Builds providers over lists of [SearchEntry], so that apps, shortcuts, settings and contacts rank alike. */
internal class EntryProviderFactory @Inject constructor(
    private val usage: UsageStore,
    private val normalizer: TextNormalizer,
    // Scanning and ranking are CPU work; the IO pool would let stale keystrokes run beside new ones.
    @DefaultDispatcher private val dispatcher: CoroutineDispatcher,
    private val collation: CurrentCollation = CurrentCollation.of(Locale.getDefault()),
) {
    fun create(
        source: SearchSource,
        entries: Flow<List<SearchEntry>>,
        profileAccess: ProfileAccess = ProfileAccess.Unrestricted,
    ): SearchProvider = EntrySearchProvider(
        source = source,
        entries = entries,
        usage = usage,
        normalizer = normalizer,
        ranker = EntryRanker(collation),
        profileAccess = profileAccess,
        dispatcher = dispatcher,
    )
}
