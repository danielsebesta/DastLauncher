package dev.sebesta.dastlauncher.data.search.settings

import android.content.Context
import android.content.Intent
import android.content.pm.ResolveInfo
import android.content.res.Configuration
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.data.search.EntryResult
import dev.sebesta.dastlauncher.data.search.SearchEntry
import dev.sebesta.dastlauncher.data.search.SearchQuery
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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.util.Locale

/**
 * Search rule 11: device settings is a fixed list shipped with the app, filtered to the pages the device answers, and
 * found by the page's name and its synonyms in the language the device is set to (acceptance 22).
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "en-rGB")
internal class SystemSettingsEntriesTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val shadows = shadowOf(context.packageManager)

    private fun answers(vararg pages: SystemSettingPage) {
        pages.forEach { page -> shadows.addResolveInfoForIntent(Intent(page.action), ResolveInfo()) }
    }

    private fun Context.entries(): List<SearchEntry> = systemSettingsEntries()

    private fun titles(): List<String> = context.entries().map { it.title }

    private fun czech(): Context {
        val configuration = Configuration(context.resources.configuration)
        configuration.setLocale(Locale.forLanguageTag("cs-CZ"))
        return context.createConfigurationContext(configuration)
    }

    @Test
    fun `a page the device does not answer is left out`() {
        assertTrue(context.entries().isEmpty())

        answers(SystemSettingPage.Wifi, SystemSettingPage.Bluetooth)

        assertEquals(listOf("Wi-Fi", "Bluetooth"), titles())
    }

    @Test
    fun `the entry counts its openings as a setting`() {
        answers(SystemSettingPage.Wifi)

        val entry = context.entries().single()

        assertEquals(SearchSource.Settings, entry.source)
        assertEquals(UsageKind.Setting, entry.usageKey?.kind)
        assertEquals(entry.id, entry.usageKey?.id)
        assertEquals("Settings", entry.subtitle)
    }

    @Test
    fun `a page is found by its name and by its synonyms`() = runTest {
        answers(SystemSettingPage.Wifi, SystemSettingPage.Notifications, SystemSettingPage.Accessibility)

        assertEquals("Wi-Fi", found(context, "wifi").single().entry.title)
        assertEquals("Accessibility", found(context, "accessibility").single().entry.title)
        assertEquals("Notifications", found(context, "alert").single().entry.title)
        assertEquals(MatchTier.Exact, found(context, "wifi").single().match.tier)
        assertEquals(MatchTier.Prefix, found(context, "accessi").single().match.tier)
    }

    @Test
    fun `the czech names are found without their accents`() = runTest {
        answers(SystemSettingPage.Wifi, SystemSettingPage.Accessibility, SystemSettingPage.DateTime)

        assertEquals("Usnadnění", found(czech(), "usnadneni").single().entry.title)
        assertEquals("Usnadnění", found(czech(), "zvetseni").single().entry.title)
        assertEquals("Datum a čas", found(czech(), "casove pasmo").single().entry.title)
    }

    @Test
    fun `the czech entry carries the english name as a further text`() {
        answers(SystemSettingPage.Accessibility)

        val entry = czech().entries().single()

        assertEquals("Usnadnění", entry.title)
        assertTrue(entry.fields.any { it.text == "Accessibility" })
    }

    @Test
    fun `every offered page opens through its public intent`() {
        SystemSettingPage.entries.forEach { page ->
            val intent = SystemSettingsEntries.intentFor(page.id)

            assertNotNull("no intent for ${page.id}", intent)
            assertEquals(page.action, intent?.action)
        }
        assertNull(SystemSettingsEntries.intentFor("not-a-page"))
    }

    private suspend fun found(context: Context, text: String): List<EntryResult> =
        EntryProviderFactory(InMemoryUsageStore(), withTransliteration, Dispatchers.Unconfined)
            .create(SearchSource.Settings, flowOf(context.entries()))
            .search(SearchQuery(text, withTransliteration))
            .first()
            .filterIsInstance<EntryResult>()
}
