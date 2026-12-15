package dev.sebesta.dastlauncher.data.search.settings

import dev.sebesta.dastlauncher.data.search.DefaultSearchEngine
import dev.sebesta.dastlauncher.data.search.EntryResult
import dev.sebesta.dastlauncher.data.search.SearchEntry
import dev.sebesta.dastlauncher.data.search.SearchResponse
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.match.MatchTier
import dev.sebesta.dastlauncher.data.search.provider.EntryProviderFactory
import dev.sebesta.dastlauncher.data.search.support.withTransliteration
import dev.sebesta.dastlauncher.data.usage.InMemoryUsageStore
import dev.sebesta.dastlauncher.data.usage.UsageKind
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LauncherSettingsEntryTest {
    private val englishEntry = LauncherSettingsEntry.entry("DastLauncher settings", "Nastavení DastLauncheru")
    private val czechEntry = LauncherSettingsEntry.entry("Nastavení DastLauncheru", "DastLauncher settings")

    private fun provider(entry: SearchEntry) =
        EntryProviderFactory(InMemoryUsageStore(), withTransliteration, Dispatchers.Unconfined)
            .create(SearchSource.Settings, flowOf(listOf(entry)))

    private fun engine(entry: SearchEntry) = DefaultSearchEngine(listOf(provider(entry)), withTransliteration)

    private fun SearchResponse.settingsTitles() =
        blocks.firstOrNull { it.source == SearchSource.Settings }?.results
            ?.map { (it as EntryResult).entry.title }.orEmpty()

    @Test
    fun `the entry counts its openings as a setting`() {
        assertEquals(UsageKind.Setting, englishEntry.usageKey?.kind)
        assertEquals(LauncherSettingsEntry.ID, englishEntry.usageKey?.id)
        assertEquals(SearchSource.Settings, englishEntry.source)
    }

    @Test
    fun `the English words find it in an English title`() = runTest {
        val engine = engine(englishEntry)

        assertEquals(
            listOf("DastLauncher settings"),
            engine.search("settings").first { it.isComplete }.settingsTitles(),
        )
        val exact = engine.search("DastLauncher settings").first { it.isComplete }
        assertEquals(listOf("DastLauncher settings"), exact.settingsTitles())
        assertEquals(MatchTier.Exact, (exact.bestMatch as EntryResult).match.tier)
        assertEquals(
            listOf("DastLauncher settings"),
            engine.search("SETTINGS").first { it.isComplete }.settingsTitles(),
        )
    }

    @Test
    fun `the Czech words find it whatever the accents`() = runTest {
        val engine = engine(englishEntry)

        assertEquals(
            listOf("DastLauncher settings"),
            engine.search("nastaveni").first { it.isComplete }.settingsTitles(),
        )
        assertEquals(
            listOf("DastLauncher settings"),
            engine.search("Nastavení DastLauncheru").first { it.isComplete }.settingsTitles(),
        )
        assertEquals(
            listOf("DastLauncher settings"),
            engine.search("NASTAVENÍ").first { it.isComplete }.settingsTitles(),
        )
    }

    @Test
    fun `the Czech title is found by the English words`() = runTest {
        val engine = engine(czechEntry)

        assertEquals(
            listOf("Nastavení DastLauncheru"),
            engine.search("settings").first { it.isComplete }.settingsTitles(),
        )
        assertEquals(
            listOf("Nastavení DastLauncheru"),
            engine.search("nastaveni").first { it.isComplete }.settingsTitles(),
        )
    }

    @Test
    fun `a strong settings match is the best match`() = runTest {
        val response = engine(englishEntry).search("settings").first { it.isComplete }

        assertTrue(response.isBestMatchFinal)
        val best = response.bestMatch as EntryResult
        assertEquals(LauncherSettingsEntry.ID, best.id)
        assertTrue(best.isStrong)
    }

    @Test
    fun `one character, blank text and other words find nothing`() = runTest {
        val engine = engine(englishEntry)

        assertTrue(engine.search("s").first { it.isComplete }.blocks.isEmpty())
        assertTrue(engine.search("").first { it.isComplete }.blocks.isEmpty())
        assertTrue(engine.search("xyzzy").first { it.isComplete }.blocks.isEmpty())
    }
}
