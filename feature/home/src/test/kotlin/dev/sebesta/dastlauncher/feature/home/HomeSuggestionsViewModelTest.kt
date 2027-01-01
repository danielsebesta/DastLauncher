package dev.sebesta.dastlauncher.feature.home

import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import dev.sebesta.dastlauncher.data.apps.libraryKey
import dev.sebesta.dastlauncher.data.library.LaunchHistoryEntry
import dev.sebesta.dastlauncher.data.notifications.AppNotifications
import dev.sebesta.dastlauncher.data.notifications.NotificationAppKey
import dev.sebesta.dastlauncher.feature.home.data.FakeAppIndexRepository
import dev.sebesta.dastlauncher.feature.home.data.FakeHomeFolderSource
import dev.sebesta.dastlauncher.feature.home.data.FakeHomeLibrarySource
import dev.sebesta.dastlauncher.feature.home.data.FakeLaunchHistory
import dev.sebesta.dastlauncher.feature.home.data.FakeSuggestionDismissalSource
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import dev.sebesta.dastlauncher.feature.home.data.toHomeSections
import dev.sebesta.dastlauncher.feature.home.suggestions.SuggestedAppsHolder
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeSuggestionsViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val index = FakeAppIndexRepository()
    private val library = FakeHomeLibrarySource()
    private val folderSource = FakeHomeFolderSource(library)
    private val launcher = RecordingAppLauncher()
    private val homeRole = MutableStateFlow(true)
    private val notificationRows = MutableStateFlow<Map<NotificationAppKey, AppNotifications>>(emptyMap())
    private val launchHistory = FakeLaunchHistory()
    private val suggestionDismissals = FakeSuggestionDismissalSource()
    private val suggestedAppsHolder = SuggestedAppsHolder(launchHistory, suggestionDismissals)

    private fun viewModel(preferences: HomePreferences = HomePreferences()) = testHomeViewModel(
        settings = FakeSettingsRepository(),
        launcher = launcher,
        appIndex = index,
        homePreferences = preferences,
        derivationDispatcher = mainDispatcherRule.testDispatcher,
        library = library,
        homeFolders = folderSource,
        homeRole = homeRole,
        rowNotifications = FixedRowNotifications(notificationRows),
        suggestedAppsHolder = suggestedAppsHolder,
    )

    private fun favourite(entries: List<AppEntry>) = runBlocking {
        entries.forEach { library.addFavourite(it) }
    }

    private fun app(label: String) = PreviewData.apps.first { it.label == label }

    private fun seedHistory(vararg standings: Pair<AppEntry, Double>) {
        launchHistory.entries.value = standings.map { (entry, score) ->
            LaunchHistoryEntry(entry.libraryKey(), score, NOW)
        }
    }

    private suspend fun ReceiveTurbine<HomeUiState>.awaitReady(): HomeUiState.Ready =
        awaitItem() as HomeUiState.Ready

    @Test
    fun theMostUsedAppsFillTheEndOfTheFavouritesUpToTheSoftCap() = runTest {
        favourite(listOf(app("Phone"), app("Messages")))
        seedHistory(
            app("Spotify") to 9.0,
            app("Weather") to 7.0,
            app("Gallery") to 5.0,
            app("Maps") to 3.0,
            app("News") to 2.0,
        )

        viewModel().uiState.test {
            val ready = awaitReady()

            assertEquals(listOf("Phone", "Messages"), ready.favourites.map { it.label })
            assertEquals(listOf("Spotify", "Weather", "Gallery", "Maps"), ready.suggestedApps.map { it.label })
        }
    }

    @Test
    fun dismissingASuggestionHidesItForGoodAndLetsTheNextAppIn() = runTest {
        favourite(listOf(app("Phone"), app("Messages")))
        seedHistory(
            app("Spotify") to 9.0,
            app("Weather") to 7.0,
            app("Gallery") to 5.0,
            app("Maps") to 3.0,
            app("News") to 2.0,
        )
        val viewModel = viewModel()

        viewModel.uiState.test {
            assertEquals("Spotify", awaitReady().suggestedApps.first().label)

            viewModel.onEvent(HomeEvent.SuggestionDismissed(app("Spotify")))
            runCurrent()

            assertEquals(setOf(app("Spotify").libraryKey()), suggestionDismissals.dismissed.value)
            assertEquals(
                listOf("Weather", "Gallery", "Maps", "News"),
                awaitReady().suggestedApps.map { it.label },
            )
        }
    }

    @Test
    fun aDismissedSuggestionComesBackWithUndo() = runTest {
        seedHistory(app("Spotify") to 9.0)
        val viewModel = viewModel()

        viewModel.uiState.test {
            assertEquals("Spotify", awaitReady().suggestedApps.first().label)

            viewModel.onEvent(HomeEvent.SuggestionDismissed(app("Spotify")))
            runCurrent()
            assertEquals(setOf(app("Spotify").libraryKey()), suggestionDismissals.dismissed.value)

            viewModel.onEvent(HomeEvent.UndoTapped)
            runCurrent()
            assertTrue(suggestionDismissals.dismissed.value.isEmpty())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun theAppSheetOffersDontSuggestOnlyWhileTheAppIsASuggestion() = runTest {
        seedHistory(app("Spotify") to 9.0)
        val viewModel = viewModel()

        viewModel.uiState.test {
            assertEquals("Spotify", awaitReady().suggestedApps.first().label)

            viewModel.onEvent(HomeEvent.AppOptionsRequested(app("Spotify")))
            runCurrent()
            assertTrue(awaitReady().optionsFor?.content?.isSuggestion == true)

            viewModel.onEvent(HomeEvent.SuggestionDismissed(app("Spotify")))
            runCurrent()
            assertEquals(false, awaitReady().optionsFor?.content?.isSuggestion)
        }
    }

    @Test
    fun withSuggestionsOffNoSuggestionIsShown() = runTest {
        seedHistory(app("Spotify") to 9.0)

        viewModel(HomePreferences(showSuggestions = false)).uiState.test {
            assertTrue(awaitReady().suggestedApps.isEmpty())
        }
    }

    @Test
    fun usageSortReordersInsideEachLetterOnlyAndSectionOrderStays() = runTest {
        seedHistory(app("Music") to 10.0, app("Maps") to 1.0)

        viewModel(HomePreferences(sortWithinSectionByUsage = true)).uiState.test {
            val ready = awaitReady()

            val appSections = PreviewData.sections.toHomeSections()
            assertEquals(appSections.map { it.label }, ready.sections.map { it.label })
            assertEquals(
                listOf("Music", "Maps", "Messages"),
                ready.sections.first { it.label == "M" }.entries.map { it.label },
            )
            assertEquals(
                appSections.first { it.label == "C" },
                ready.sections.first { it.label == "C" },
            )
        }
    }

    @Test
    fun alphabeticalOrderIsUntouchedByUsageHistoryWhileUsageSortIsOff() = runTest {
        seedHistory(app("Music") to 10.0, app("Maps") to 1.0)

        viewModel().uiState.test {
            assertEquals(PreviewData.sections.toHomeSections(), awaitReady().sections)
        }
    }

    private companion object {
        const val NOW = 1_700_000_000_000L
    }
}
