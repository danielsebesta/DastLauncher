package dev.sebesta.dastlauncher.feature.home

import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import dev.sebesta.dastlauncher.core.gestures.BoundAppProfile
import dev.sebesta.dastlauncher.core.gestures.ConfigurableGesture
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeGestureBindingsViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val launcher = RecordingAppLauncher()
    private val settings = FakeSettingsRepository()
    private val maps = PreviewData.apps.first { it.label == "Maps" }

    private fun viewModel() = testHomeViewModel(settings, launcher)

    private suspend fun ReceiveTurbine<HomeUiState>.awaitReady(): HomeUiState.Ready =
        awaitItem() as HomeUiState.Ready

    @Test
    fun gestureBindingsReachReadyStateAndDispatchLockQuickSettingsAndApp() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            assertEquals(GestureBindings.Defaults, awaitReady().gestures)

            val updated = GestureBindings.Defaults
                .with(ConfigurableGesture.SwipeUp, GestureAction.Nothing)
                .with(ConfigurableGesture.DoubleTap, GestureAction.LockScreen)
            settings.setGestures(updated)
            assertEquals(updated, awaitReady().gestures)

            viewModel.onEvent(HomeEvent.LockScreenRequested)
            assertEquals(1, awaitReady().lockRequests)

            viewModel.onEvent(HomeEvent.ScreenLockUnavailable)
            assertEquals(HomeMessage.ScreenLockUnavailable, awaitReady().message)

            viewModel.onEvent(HomeEvent.QuickSettingsUnavailable)
            assertEquals(HomeMessage.QuickSettingsUnavailable, awaitReady().message)

            viewModel.onEvent(
                HomeEvent.BoundAppRequested(
                    GestureAction.OpenApp(maps.id.packageName, maps.id.activityName, BoundAppProfile.Personal),
                ),
            )
            assertEquals(listOf(maps.id), launcher.launched.map { it.first })
        }
    }

    @Test
    fun bothRowSwipeBindingsReachHomeAndDefaultToTheRowPopup() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            val defaults = awaitReady().gestures
            assertEquals(GestureAction.OpenAppSheet, defaults.rowSwipeTowardThumb)
            assertEquals(GestureAction.OpenAppSheet, defaults.rowSwipeTowardOther)

            settings.setGestures(
                GestureBindings.Defaults
                    .with(ConfigurableGesture.RowSwipeTowardThumb, GestureAction.OpenAppInfo)
                    .with(ConfigurableGesture.RowSwipeTowardOther, GestureAction.Nothing),
            )
            val updated = awaitReady().gestures
            assertEquals(GestureAction.OpenAppInfo, updated.rowSwipeTowardThumb)
            assertEquals(GestureAction.Nothing, updated.rowSwipeTowardOther)
        }
    }
}
