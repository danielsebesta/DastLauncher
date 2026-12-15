package dev.sebesta.dastlauncher.feature.settings

import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import dev.sebesta.dastlauncher.feature.settings.backup.fakes.FakeLauncherSettingsStore
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeCustomFontStore
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeGlancePreferences
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeGlobalIconPackSettings
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeHomeRoleRepository
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeInstallSource
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeLockServiceStatus
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeNotificationAccess
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeSettingsRepository
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeSettingsStrings
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeWebEngineRepository
import dev.sebesta.dastlauncher.feature.settings.onboarding.ui.FakeAppIndexRepository
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsSearchViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val strings = FakeSettingsStrings(
        mapOf(
            R.string.settings_thumb_side_title to "Thumb side",
            R.string.settings_accent_preset_title to "Preset accent",
        ),
    )

    private fun viewModel() = SettingsViewModel(
        settings = FakeSettingsRepository(),
        webEngines = FakeWebEngineRepository(),
        homeRole = FakeHomeRoleRepository(isHomeAppOnDevice = true),
        appIndex = FakeAppIndexRepository(),
        lockStatus = FakeLockServiceStatus(),
        notificationAccess = FakeNotificationAccess(),
        installSource = FakeInstallSource(),
        launcherSettings = FakeLauncherSettingsStore(),
        appVersion = { "0.1.0" },
        iconPackSettings = FakeGlobalIconPackSettings(),
        strings = strings,
        glancePreferences = FakeGlancePreferences(),
        customFonts = FakeCustomFontStore(),
    )

    @Test
    fun aQueryPublishesWhatItFinds() = withViewModel { viewModel ->
        viewModel.onEvent(SettingsEvent.SearchQueryChanged("thumb"))

        val state = settled()
        assertEquals("thumb", state.searchQuery)
        assertEquals(listOf(SearchableSetting.ThumbSide), state.searchResults)
    }

    @Test
    fun aQueryNothingMatchesKeepsItsTextAndFindsNothing() = withViewModel { viewModel ->
        viewModel.onEvent(SettingsEvent.SearchQueryChanged("bluetooth"))

        val state = settled()
        assertEquals("bluetooth", state.searchQuery)
        assertEquals(emptyList<SearchableSetting>(), state.searchResults)
    }

    @Test
    fun aResultOpensItsPageAndPointsAtTheRowOnce() = withViewModel { viewModel ->
        viewModel.onEvent(SettingsEvent.SearchResultOpened(SearchableSetting.ThumbSide))

        val opened = settled()
        assertEquals(SettingsPage.Home, opened.page)
        assertEquals(SearchableSetting.ThumbSide, opened.highlight)

        viewModel.onEvent(SettingsEvent.HighlightShown)

        assertEquals(null, settled().highlight)
    }

    @Test
    fun aRowThatIsNotShownYetPointsAtTheChoiceThatShowsIt() = withViewModel { viewModel ->
        viewModel.onEvent(SettingsEvent.SearchResultOpened(SearchableSetting.PresetAccent))

        assertEquals(SearchableSetting.AccentSource, settled().highlight)
    }

    @Test
    fun leavingThePageDropsTheHighlightAndKeepsTheQuery() = withViewModel { viewModel ->
        viewModel.onEvent(SettingsEvent.SearchQueryChanged("thumb"))
        viewModel.onEvent(SettingsEvent.SearchResultOpened(SearchableSetting.ThumbSide))
        settled()

        viewModel.onEvent(SettingsEvent.PageClosed)

        val root = settled()
        assertEquals(SettingsPage.Root, root.page)
        assertEquals(null, root.highlight)
        assertEquals("thumb", root.searchQuery)
    }

    private fun withViewModel(test: suspend Subscription.(SettingsViewModel) -> Unit) = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitItem()
            Subscription(this@runTest, this).test(viewModel)
            cancelAndIgnoreRemainingEvents()
        }
    }

    private class Subscription(private val scope: TestScope, private val states: ReceiveTurbine<SettingsUiState>) {
        fun settled(): SettingsUiState {
            scope.advanceUntilIdle()
            return states.expectMostRecentItem()
        }
    }
}
