package dev.sebesta.dastlauncher.data.search.settings

import android.content.Context
import android.content.Intent
import android.content.pm.ResolveInfo
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.data.search.EntryResult
import dev.sebesta.dastlauncher.data.search.SearchProvider
import dev.sebesta.dastlauncher.data.search.SearchQuery
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.provider.EntryProviderFactory
import dev.sebesta.dastlauncher.data.search.support.withTransliteration
import dev.sebesta.dastlauncher.data.usage.InMemoryUsageStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * The settings entries follow the per-app language (Android 13): the flow search collects re-reads the app's
 * locales, so after a switch the next search answers in the new language, with no process restart. Within one
 * language the built list is reused, so a keystroke never reads the package manager again.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "en")
internal class SettingsEntriesLocaleTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Before
    fun answerEveryPage() {
        val packageManager = shadowOf(context.packageManager)
        SystemSettingPage.entries.forEach { page ->
            packageManager.addResolveInfoForIntent(Intent(page.action), ResolveInfo())
        }
    }

    @Test
    fun `the entries change language when the app language changes`() = runTest {
        val provider = EntryProviderFactory(InMemoryUsageStore(), withTransliteration, Dispatchers.Unconfined)
            .create(SearchSource.Settings, context.settingsEntriesFlow())

        RuntimeEnvironment.setQualifiers("de")
        assertEquals("Datum und Uhrzeit", dateTimeTitle(provider, "uhrzeit"))
        RuntimeEnvironment.setQualifiers("pl")
        assertEquals("Data i godzina", dateTimeTitle(provider, "godzina"))
        RuntimeEnvironment.setQualifiers("ar")
        assertEquals("التاريخ والوقت", dateTimeTitle(provider, "ساعة"))
    }

    @Test
    fun `the built list is reused while the language stays the same`() = runTest {
        RuntimeEnvironment.setQualifiers("de")
        val entries = context.settingsEntriesFlow()

        assertSame(entries.first(), entries.first())
    }

    private suspend fun dateTimeTitle(provider: SearchProvider, text: String): String =
        provider.search(SearchQuery(text, withTransliteration)).first()
            .filterIsInstance<EntryResult>()
            .single { it.entry.id == SystemSettingPage.DateTime.id }
            .entry.title
}
