package dev.sebesta.dastlauncher.feature.settings

import androidx.lifecycle.SavedStateHandle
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
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeNotificationRules
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeSearchOptionPreferences
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeSettingsRepository
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeSettingsStrings
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeWebEngineRepository
import dev.sebesta.dastlauncher.feature.settings.onboarding.ui.FakeAppIndexRepository
import dev.sebesta.dastlauncher.feature.settings.onboarding.ui.FakeLibraryStore
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsSearchViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val strings = FakeSettingsStrings(
        mapOf(
            R.string.settings_thumb_side_title to "Position",
            R.string.settings_private_space_title to "Private space",
            R.string.settings_private_space_hide_title to "Hide when locked",
            R.string.settings_search_synonyms_private_space to "soukromý prostor",
            R.string.settings_language_title to "Language",
            R.string.settings_search_synonyms_language to
                "language, locale, system language, app language, translation",
        ),
    )

    private fun viewModel(sdk: Int = 0) = SettingsViewModel(
        settings = FakeSettingsRepository(),
        webEngines = FakeWebEngineRepository(),
        searchOptions = FakeSearchOptionPreferences(),
        homeRole = FakeHomeRoleRepository(isHomeAppOnDevice = true),
        appIndex = FakeAppIndexRepository(),
        lockStatus = FakeLockServiceStatus(),
        notificationAccess = FakeNotificationAccess(),
        installSource = FakeInstallSource(),
        launcherSettings = FakeLauncherSettingsStore(),
        appVersion = FakeAppVersionSource("0.1.0"),
        iconPackSettings = FakeGlobalIconPackSettings(),
        strings = strings,
        glancePreferences = FakeGlancePreferences(),
        customFonts = FakeCustomFontStore(),
        deviceSdk = DeviceSdk { sdk },
        savedState = SavedStateHandle(),
        notificationRules = FakeNotificationRules(),
        library = FakeLibraryStore(),
    )

    @Test
    fun aQueryPublishesWhatItFinds() = withViewModel { viewModel ->
        viewModel.onEvent(SettingsEvent.SearchQueryChanged("position"))

        val state = settled()
        assertEquals("position", state.searchQuery)
        assertEquals(listOf(SearchableSetting.ThumbSide), state.searchResults)
    }

    @Test
    fun languageIsFindableByItsEnglishTerms() = withViewModel { viewModel ->
        viewModel.onEvent(SettingsEvent.SearchQueryChanged("language"))
        assertEquals(listOf(SearchableSetting.Language), settled().searchResults)
        viewModel.onEvent(SettingsEvent.SearchQueryChanged("locale"))
        assertEquals(listOf(SearchableSetting.Language), settled().searchResults)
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
        assertEquals(SettingsPage.Rail, opened.page)
        assertEquals(SearchableSetting.ThumbSide, opened.highlight)

        viewModel.onEvent(SettingsEvent.HighlightShown)

        assertEquals(null, settled().highlight)
    }

    @Test
    fun aRowThatIsNotShownYetPointsAtTheChoiceThatShowsIt() = withViewModel { viewModel ->
        viewModel.onEvent(SettingsEvent.SearchResultOpened(SearchableSetting.NotificationSummaryTimes))

        assertEquals(SearchableSetting.NotificationSummary, settled().highlight)
    }

    @Test
    fun leavingThePageDropsTheHighlightAndKeepsTheQuery() = withViewModel { viewModel ->
        viewModel.onEvent(SettingsEvent.SearchQueryChanged("position"))
        viewModel.onEvent(SettingsEvent.SearchResultOpened(SearchableSetting.ThumbSide))
        settled()

        viewModel.onEvent(SettingsEvent.PageClosed)

        val root = settled()
        assertEquals(SettingsPage.Root, root.page)
        assertEquals(null, root.highlight)
        assertEquals("position", root.searchQuery)
    }

    @Test
    fun privateSpaceResultsNeedAndroid15() {
        withViewModel(sdk = 35) { viewModel ->
            viewModel.onEvent(SettingsEvent.SearchQueryChanged("private space"))

            val state = settled()
            assertTrue(SearchableSetting.PrivateSpace in state.searchResults)
            assertTrue(SearchableSetting.PrivateSpaceHideWhenLocked in state.searchResults)
        }
        withViewModel(sdk = 34) { viewModel ->
            viewModel.onEvent(SettingsEvent.SearchQueryChanged("private space"))

            assertEquals(emptyList<SearchableSetting>(), settled().searchResults)
        }
    }

    private fun withViewModel(
        sdk: Int = 0,
        test: suspend Subscription.(SettingsViewModel) -> Unit,
    ) = runTest {
        val viewModel = viewModel(sdk)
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
