package dev.sebesta.dastlauncher.feature.home

import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import dev.sebesta.dastlauncher.data.homerole.HomeRoleRepository
import dev.sebesta.dastlauncher.feature.home.data.AppKey
import dev.sebesta.dastlauncher.feature.home.data.AppLauncher
import dev.sebesta.dastlauncher.feature.home.data.FakeHomeAppsSource
import dev.sebesta.dastlauncher.feature.home.data.HomeAppsSnapshot
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import dev.sebesta.dastlauncher.feature.home.data.HomePreferencesSource
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import dev.sebesta.dastlauncher.feature.home.data.SourceBounds
import dev.sebesta.dastlauncher.feature.home.list.ListLayerState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class HomeViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val apps = FakeHomeAppsSource()
    private val launcher = RecordingAppLauncher()
    private val homeRole = MutableStateFlow(true)

    private fun viewModel() = HomeViewModel(
        appsSource = apps,
        preferencesSource = object : HomePreferencesSource {
            override val preferences: Flow<HomePreferences> = flowOf(HomePreferences())
        },
        homeRoleRepository = object : HomeRoleRepository {
            override val isHomeApp: StateFlow<Boolean> = homeRole

            override fun refresh() = Unit
        },
        appLauncher = launcher,
    )

    private val maps = PreviewData.apps.first { it.label == "Maps" }

    @Test
    fun showsLoadingUntilTheAppsArrive() = runTest {
        apps.current.value = HomeAppsSnapshot.Loading

        viewModel().uiState.test {
            assertEquals(HomeUiState.Loading, awaitItem())
            apps.current.value = PreviewData.loaded
            assertTrue(awaitItem() is HomeUiState.Ready)
        }
    }

    @Test
    fun showsAFailureWhenTheAppsCannotBeRead() = runTest {
        apps.current.value = HomeAppsSnapshot.Failed

        viewModel().uiState.test {
            assertEquals(HomeUiState.Failed, awaitItem())
        }
    }

    @Test
    fun startsOnTheHomeLayerWithFavouritesAndSections() = runTest {
        viewModel().uiState.test {
            val ready = awaitReady()
            assertEquals(ListLayerState.Home, ready.layer)
            assertEquals(PreviewData.favourites, ready.favourites)
            assertEquals(PreviewData.sections, ready.sections)
        }
    }

    @Test
    fun selectingARailEntryShowsThatSectionBecauseEntryZeroIsHome() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitReady()

            viewModel.onEvent(HomeEvent.RailSelected(entry = 3))

            assertEquals(ListLayerState.Scrubbing(section = 2, before = ListLayerState.Home), awaitReady().layer)
        }
    }

    @Test
    fun releasingOnASectionKeepsItParkedAndReleasingOnHomeClosesTheList() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitReady()

            viewModel.onEvent(HomeEvent.RailSelected(entry = 2))
            awaitReady()
            viewModel.onEvent(HomeEvent.RailReleased(entry = 2))
            assertEquals(ListLayerState.Parked(section = 1), awaitReady().layer)

            viewModel.onEvent(HomeEvent.RailSelected(entry = 0))
            awaitReady()
            viewModel.onEvent(HomeEvent.RailReleased(entry = 0))
            assertEquals(ListLayerState.Home, awaitReady().layer)
        }
    }

    @Test
    fun cancellingTheScrubRestoresTheLayerBeforeTheTouch() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitReady()
            viewModel.onEvent(HomeEvent.RailSelected(entry = 4))
            awaitReady()

            viewModel.onEvent(HomeEvent.RailCancelled)

            assertEquals(ListLayerState.Home, awaitReady().layer)
        }
    }

    @Test
    fun stoppingResetsTheListToTheHomeLayer() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitReady()
            viewModel.onEvent(HomeEvent.OpenAppListRequested)
            awaitReady()

            viewModel.onEvent(HomeEvent.Stopped)

            assertEquals(ListLayerState.Home, awaitReady().layer)
        }
    }

    @Test
    fun aSectionThatDisappearsFallsBackToTheLastOne() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitReady()
            viewModel.onEvent(HomeEvent.RailSelected(entry = PreviewData.sections.size))
            viewModel.onEvent(HomeEvent.RailReleased(entry = PreviewData.sections.size))
            awaitReady()

            apps.current.value = HomeAppsSnapshot.Loaded(emptyList(), PreviewData.sections.take(2))

            assertEquals(ListLayerState.Parked(section = 1), expectMostRecentItem().asReady().layer)
        }
    }

    @Test
    fun launchingAnAppPassesTheSourceBounds() = runTest {
        val viewModel = viewModel()
        val bounds = SourceBounds(1, 2, 3, 4)

        viewModel.onEvent(HomeEvent.AppLaunchRequested(maps, bounds))

        assertEquals(listOf(maps.key to bounds), launcher.launched)
    }

    @Test
    fun aFailedLaunchShowsAMessageAndReadsTheAppsAgain() = runTest {
        launcher.canLaunch = false
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitReady()

            viewModel.onEvent(HomeEvent.AppLaunchRequested(maps, bounds = null))

            assertEquals(HomeMessage.AppUnavailable("Maps"), awaitReady().message)
            assertEquals(1, apps.refreshCount)

            viewModel.onEvent(HomeEvent.MessageShown)
            assertNull(awaitReady().message)
        }
    }

    @Test
    fun optionsOpenAndCloseForOneApp() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitReady()

            viewModel.onEvent(HomeEvent.AppOptionsRequested(maps))
            assertEquals(maps, awaitReady().optionsFor)

            viewModel.onEvent(HomeEvent.AppOptionsDismissed)
            assertNull(awaitReady().optionsFor)
        }
    }

    @Test
    fun changingAFavouriteUpdatesTheListAndClosesTheOptions() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitReady()
            viewModel.onEvent(HomeEvent.AppOptionsRequested(maps))
            awaitReady()

            viewModel.onEvent(HomeEvent.FavouriteChanged(maps.copy(isFavourite = false), favourite = true))

            val ready = expectMostRecentItem().asReady()
            assertTrue(ready.favourites.any { it.key == maps.key })
            assertNull(ready.optionsFor)
        }
    }

    @Test
    fun openingAppInfoClosesTheOptionsAndAsksTheLauncher() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitReady()
            viewModel.onEvent(HomeEvent.AppOptionsRequested(maps))
            awaitReady()

            viewModel.onEvent(HomeEvent.AppInfoRequested(maps))

            assertNull(awaitReady().optionsFor)
            assertEquals(listOf(maps.key), launcher.infoOpened)
        }
    }

    @Test
    fun theRailExclusionIsLimitedOnlyWhileAnotherAppIsHome() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            assertFalse(awaitReady().exclusionLimited)

            homeRole.value = false

            assertTrue(awaitReady().exclusionLimited)
        }
    }

    @Test
    fun startingAndRetryingReadTheAppsAgain() = runTest {
        val viewModel = viewModel()

        viewModel.onEvent(HomeEvent.Started)
        viewModel.onEvent(HomeEvent.RetryRequested)

        assertEquals(2, apps.refreshCount)
    }

    private suspend fun ReceiveTurbine<HomeUiState>.awaitReady(): HomeUiState.Ready =
        awaitItem().asReady()

    private fun HomeUiState.asReady(): HomeUiState.Ready = this as HomeUiState.Ready

    private class RecordingAppLauncher : AppLauncher {
        var canLaunch = true
        val launched = mutableListOf<Pair<AppKey, SourceBounds?>>()
        val infoOpened = mutableListOf<AppKey>()

        override fun launch(key: AppKey, sourceBounds: SourceBounds?): Boolean {
            launched += key to sourceBounds
            return canLaunch
        }

        override fun openAppInfo(key: AppKey, sourceBounds: SourceBounds?): Boolean {
            infoOpened += key
            return true
        }
    }
}
