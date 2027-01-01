package dev.sebesta.dastlauncher.data.search.support

import dev.sebesta.dastlauncher.data.search.provider.CurrentCollation
import dev.sebesta.dastlauncher.data.search.provider.EntryProviderFactory
import dev.sebesta.dastlauncher.data.usage.InMemoryUsageStore
import dev.sebesta.dastlauncher.data.usage.UsageStore
import kotlinx.coroutines.Dispatchers
import java.text.Collator
import java.util.Locale

internal fun testEntryProviderFactory(usage: UsageStore = InMemoryUsageStore()): EntryProviderFactory {
    val collator = Collator.getInstance(Locale.getDefault())
    return EntryProviderFactory(usage, withTransliteration, Dispatchers.Unconfined, CurrentCollation { collator })
}
