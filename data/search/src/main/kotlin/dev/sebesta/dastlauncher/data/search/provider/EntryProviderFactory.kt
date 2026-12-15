package dev.sebesta.dastlauncher.data.search.provider

import dev.sebesta.dastlauncher.core.common.IoDispatcher
import dev.sebesta.dastlauncher.data.search.SearchEntry
import dev.sebesta.dastlauncher.data.search.SearchProvider
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.normalize.TextNormalizer
import dev.sebesta.dastlauncher.data.search.rank.EntryRanker
import dev.sebesta.dastlauncher.data.usage.UsageStore
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import java.text.Collator
import java.util.Locale
import javax.inject.Inject

/** Builds providers over lists of [SearchEntry], so that apps, shortcuts, settings and contacts rank alike. */
internal class EntryProviderFactory @Inject constructor(
    private val usage: UsageStore,
    private val normalizer: TextNormalizer,
    @IoDispatcher private val dispatcher: CoroutineDispatcher,
) {
    fun create(
        source: SearchSource,
        entries: Flow<List<SearchEntry>>,
        profileAccess: ProfileAccess = ProfileAccess.Unrestricted,
        locale: Locale = Locale.getDefault(),
    ): SearchProvider {
        val collator = Collator.getInstance(locale)
        return EntrySearchProvider(
            source = source,
            entries = entries,
            usage = usage,
            normalizer = normalizer,
            ranker = EntryRanker(collator::compare),
            profileAccess = profileAccess,
            dispatcher = dispatcher,
        )
    }
}
