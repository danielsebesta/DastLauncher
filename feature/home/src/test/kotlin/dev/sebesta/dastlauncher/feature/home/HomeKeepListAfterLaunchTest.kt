package dev.sebesta.dastlauncher.feature.home

import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import dev.sebesta.dastlauncher.data.usage.ResumedApps
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import dev.sebesta.dastlauncher.feature.home.returning.ClosingApp
import dev.sebesta.dastlauncher.feature.home.returning.LaunchReturnPolicy
import dev.sebesta.dastlauncher.feature.home.returning.ReturnLayer
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeKeepListAfterLaunchTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val maps = PreviewData.apps.first { it.label == "Maps" }
    private var elapsed = 0L

    private fun viewModel() = testHomeViewModel(
        FakeSettingsRepository(),
        returnPolicy = LaunchReturnPolicy(
            resumedApps = ResumedApps.None,
            elapsedClock = { elapsed },
            wallClock = { elapsed },
        ),
    )

    private suspend fun ReceiveTurbine<HomeUiState>.awaitReady(): HomeUiState.Ready =
        awaitItem() as HomeUiState.Ready

    private fun HomeViewModel.ready(): HomeUiState.Ready = uiState.value as HomeUiState.Ready

    private fun HomeViewModel.openTheListAndLaunch() {
        onEvent(HomeEvent.Started)
        onEvent(HomeEvent.Resumed)
        onEvent(HomeEvent.AppListOpenChanged(open = true))
        onEvent(HomeEvent.AppLaunchRequested(maps, bounds = null))
    }

    private fun HomeViewModel.launchFromTheOpenList() {
        openTheListAndLaunch()
        elapsed += 300
        onEvent(HomeEvent.Stopped)
    }

    private fun closing(app: AppEntryId) = ClosingApp(app.packageName, app.activityName, app.profileSerial)

    private fun HomeViewModel.returnWithTheHomeGesture(from: ClosingApp? = closing(maps.id)) {
        onEvent(HomeEvent.Started)
        onHomePressed(from)
        onEvent(HomeEvent.Resumed)
    }

    private fun withTheOpenList(block: suspend ReceiveTurbine<HomeUiState>.(HomeViewModel) -> Unit) = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            awaitReady()
            block(viewModel)
            cancelAndIgnoreRemainingEvents()
        }
    }

    private suspend fun ReceiveTurbine<HomeUiState>.assertComesToRest(viewModel: HomeViewModel) {
        while (awaitReady().restRequests < 1) Unit
        assertEquals(1, viewModel.ready().restRequests)
        assertEquals(ReturnLayer.Home, viewModel.returnLayer())
    }

    private fun assertKeepsTheList(viewModel: HomeViewModel) {
        assertEquals(0, viewModel.ready().restRequests)
        assertEquals(ReturnLayer.AppList, viewModel.returnLayer())
    }

    @Test
    fun theHomeGestureKeepsTheListAfterSecondsAndAfterHalfAMinute() {
        listOf(2_000L, 30_000L, 3_600_000L).forEach { stay ->
            withTheOpenList { viewModel ->
                viewModel.launchFromTheOpenList()
                elapsed += stay

                viewModel.returnWithTheHomeGesture()

                assertKeepsTheList(viewModel)
            }
        }
    }

    @Test
    fun backAndTheHomeButtonKeepTheListToo() {
        withTheOpenList { viewModel ->
            viewModel.launchFromTheOpenList()
            elapsed += 30_000
            viewModel.onEvent(HomeEvent.Started)
            viewModel.onEvent(HomeEvent.Resumed)
            assertKeepsTheList(viewModel)
        }
        withTheOpenList { viewModel ->
            viewModel.launchFromTheOpenList()
            elapsed += 30_000
            viewModel.returnWithTheHomeGesture(from = null)
            assertKeepsTheList(viewModel)
        }
    }

    @Test
    fun aFavouriteOpenedFromTheListReturnsToTheListAndNotToHome() = withTheOpenList { viewModel ->
        viewModel.onEvent(HomeEvent.AddFavourite(maps))
        viewModel.launchFromTheOpenList()
        elapsed += 2_000

        viewModel.returnWithTheHomeGesture()

        assertEquals(ReturnLayer.AppList, viewModel.returnLayer())
    }

    @Test
    fun theHomeGestureFromAnotherAppComesToRest() = withTheOpenList { viewModel ->
        viewModel.launchFromTheOpenList()
        elapsed += 2_000

        viewModel.returnWithTheHomeGesture(from = ClosingApp("com.example.chat", "com.example.chat.Main", 0L))

        assertComesToRest(viewModel)
    }

    @Test
    fun theHomeGestureKeepsTheListEvenBeforeTheAppCoversHome() = withTheOpenList { viewModel ->
        viewModel.openTheListAndLaunch()
        elapsed += 300

        viewModel.onHomePressed(closing(maps.id))
        viewModel.onEvent(HomeEvent.Resumed)

        assertKeepsTheList(viewModel)
    }

    @Test
    fun pressingHomeOnceMoreOnTheKeptListComesToRest() = withTheOpenList { viewModel ->
        viewModel.launchFromTheOpenList()
        elapsed += 500
        viewModel.returnWithTheHomeGesture()

        viewModel.onEvent(HomeEvent.HomePressed)

        assertComesToRest(viewModel)
    }

    @Test
    fun turningTheScreenOffWhileAwayComesToRest() = withTheOpenList { viewModel ->
        viewModel.launchFromTheOpenList()

        viewModel.onEvent(HomeEvent.ScreenTurnedOff)
        elapsed += 500
        viewModel.returnWithTheHomeGesture()

        while (awaitReady().restRequests < 1) Unit
        assertEquals(ReturnLayer.Home, viewModel.returnLayer())
    }

    @Test
    fun aGlimpseOfHomeDuringTheBackGestureKeepsTheList() = withTheOpenList { viewModel ->
        viewModel.launchFromTheOpenList()
        viewModel.onEvent(HomeEvent.Started)
        viewModel.onEvent(HomeEvent.Stopped)

        viewModel.returnWithTheHomeGesture()

        assertKeepsTheList(viewModel)
    }

    @Test
    fun leavingAgainWithoutOpeningAnAppComesToRest() = withTheOpenList { viewModel ->
        viewModel.launchFromTheOpenList()
        viewModel.returnWithTheHomeGesture()

        viewModel.onEvent(HomeEvent.Stopped)

        while (awaitReady().restRequests < 1) Unit
    }

    @Test
    fun anAppOpenedWhileSearchCoversHomeNeverKeepsTheList() = withTheOpenList { viewModel ->
        viewModel.onEvent(HomeEvent.Started)
        viewModel.onEvent(HomeEvent.AppListOpenChanged(open = true))
        viewModel.onEvent(HomeEvent.SearchCoveredChanged(covered = true))

        viewModel.onEvent(HomeEvent.Stopped)

        assertComesToRest(viewModel)
    }
}
