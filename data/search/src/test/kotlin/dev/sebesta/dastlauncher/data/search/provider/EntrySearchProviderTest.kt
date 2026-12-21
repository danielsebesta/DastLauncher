package dev.sebesta.dastlauncher.data.search.provider

import dev.sebesta.dastlauncher.data.search.EntryResult
import dev.sebesta.dastlauncher.data.search.SearchEntry
import dev.sebesta.dastlauncher.data.search.SearchQuery
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.support.withTransliteration
import dev.sebesta.dastlauncher.data.usage.InMemoryUsageStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class EntrySearchProviderTest {
    private val factory = EntryProviderFactory(InMemoryUsageStore(), withTransliteration, Dispatchers.Unconfined)

    @Test
    fun `an entry a source hands over twice is found once`() = runTest {
        ENTRY_SOURCES.forEach { source ->
            val entries = listOf(
                SearchEntry(source, id = "same", title = "Wallpaper"),
                SearchEntry(source, id = "same", title = "Wallpaper"),
                SearchEntry(source, id = "other", title = "Wallpaper styles"),
            )

            val ids = factory.create(source, flowOf(entries))
                .search(SearchQuery("wa", withTransliteration))
                .first()
                .map { (it as EntryResult).id }

            assertEquals("$source", listOf("other", "same"), ids.sorted())
        }
    }

    private companion object {
        val ENTRY_SOURCES = listOf(
            SearchSource.Apps,
            SearchSource.Contacts,
            SearchSource.Shortcuts,
            SearchSource.Settings,
        )
    }
}
