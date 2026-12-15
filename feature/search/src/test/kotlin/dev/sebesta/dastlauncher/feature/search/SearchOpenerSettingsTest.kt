package dev.sebesta.dastlauncher.feature.search

import dev.sebesta.dastlauncher.data.search.EntryResult
import dev.sebesta.dastlauncher.data.search.SearchEntry
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.match.FieldMatch
import dev.sebesta.dastlauncher.data.search.match.FieldRole
import dev.sebesta.dastlauncher.data.search.match.MatchTier
import dev.sebesta.dastlauncher.data.search.settings.LauncherSettingsEntry
import dev.sebesta.dastlauncher.data.usage.UsageKey
import dev.sebesta.dastlauncher.data.usage.UsageKind
import dev.sebesta.dastlauncher.feature.search.data.PrivateSpaceSearchOpener
import dev.sebesta.dastlauncher.feature.search.fakes.FakeAppIndexRepository
import dev.sebesta.dastlauncher.feature.search.fakes.FakeAppLauncher
import dev.sebesta.dastlauncher.feature.search.fakes.FakeChipRunner
import dev.sebesta.dastlauncher.feature.search.fakes.FakeContactOpener
import dev.sebesta.dastlauncher.feature.search.fakes.FakeLauncherSettingsOpener
import dev.sebesta.dastlauncher.feature.search.fakes.FakePrivateSpaceSettingsOpener
import dev.sebesta.dastlauncher.feature.search.fakes.FakeResultCopier
import dev.sebesta.dastlauncher.feature.search.fakes.FakeShortcutLauncher
import dev.sebesta.dastlauncher.feature.search.fakes.FakeStoreSearch
import dev.sebesta.dastlauncher.feature.search.fakes.FakeSystemSettingsOpener
import dev.sebesta.dastlauncher.feature.search.model.SearchMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Search rule 11: a settings row either opens DastLauncher's own settings or the device page it stands for, and a
 * device that no longer answers the page keeps search open with its snackbar.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class SearchOpenerSettingsTest {
    private val index = FakeAppIndexRepository()
    private val systemSettingsOpener = FakeSystemSettingsOpener()

    private fun opener(scope: CoroutineScope) = SearchOpener(
        index,
        FakeAppLauncher(),
        FakeContactOpener(),
        FakeShortcutLauncher(),
        FakeResultCopier(),
        FakeChipRunner(),
        FakeStoreSearch(),
        FakeLauncherSettingsOpener(),
        PrivateSpaceSearchOpener(index, FakePrivateSpaceSettingsOpener(), scope),
        systemSettingsOpener,
    )

    private fun settingsResult(id: String, title: String, usageKey: UsageKey?) = EntryResult(
        SearchEntry(
            source = SearchSource.Settings,
            id = id,
            title = title,
            subtitle = "Settings",
            usageKey = usageKey,
        ),
        FieldMatch(MatchTier.Exact, FieldRole.Shown, 0, 0, 0, emptyList()),
        usageLevel = 0,
    )

    @Test
    fun `a device settings row opens that page and counts the opening`() = runTest {
        val key = UsageKey(UsageKind.Setting, "system-setting:wifi")
        val outcome = opener(CoroutineScope(UnconfinedTestDispatcher(testScheduler)))
            .open(settingsResult("system-setting:wifi", "Wi-Fi", key), text = "wifi")

        assertEquals(listOf("system-setting:wifi"), systemSettingsOpener.opened)
        assertEquals(SearchOutcome.Opened(key), outcome)
    }

    @Test
    fun `a page the device no longer answers keeps search open and says so`() = runTest {
        systemSettingsOpener.succeeds = false

        val outcome = opener(CoroutineScope(UnconfinedTestDispatcher(testScheduler)))
            .open(settingsResult("system-setting:nfc", "NFC", null), text = "nfc")

        assertEquals(SearchOutcome.Kept(SearchMessage.NothingCanOpen), outcome)
    }

    @Test
    fun `DastLauncher's own settings still opens its own screen`() = runTest {
        val launcherSettings = FakeLauncherSettingsOpener()
        val opener = SearchOpener(
            index,
            FakeAppLauncher(),
            FakeContactOpener(),
            FakeShortcutLauncher(),
            FakeResultCopier(),
            FakeChipRunner(),
            FakeStoreSearch(),
            launcherSettings,
            PrivateSpaceSearchOpener(
                index,
                FakePrivateSpaceSettingsOpener(),
                CoroutineScope(UnconfinedTestDispatcher(testScheduler)),
            ),
            systemSettingsOpener,
        )

        opener.open(settingsResult(LauncherSettingsEntry.ID, "DastLauncher settings", null), text = "settings")

        assertEquals(1, launcherSettings.opened)
        assertTrue(systemSettingsOpener.opened.isEmpty())
    }
}
