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

    @Test
    fun `wildcards match whole names in apps and settings alike`() = runTest {
        listOf(SearchSource.Apps, SearchSource.Settings).forEach { source ->
            val entries = listOf("Bluetooth", "Mobilní síť", "Hesla a účty", "Motorola Moto", "Wi-Fi")
                .map { SearchEntry(source, id = it, title = it) }
            val provider = factory.create(source, flowOf(entries))
            suspend fun found(text: String) = provider.search(SearchQuery(text, withTransliteration)).first()
                .map { (it as EntryResult).id }.toSet()

            assertEquals("$source", setOf("Mobilní síť", "Motorola Moto"), found("mo*"))
            assertEquals("$source", setOf("Mobilní síť"), found("*SIT"))
            assertEquals("$source", setOf("Hesla a účty"), found("*ucty*"))
            assertEquals("$source", setOf("Bluetooth"), found("bl?etooth"))
            assertEquals("$source", setOf("Wi-Fi"), found("w?f?"))
            assertEquals("$source", emptySet<String>(), found("oto*"))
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
