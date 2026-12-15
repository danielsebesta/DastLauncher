package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import app.cash.turbine.test
import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import kotlinx.coroutines.flow.filterNot
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class OnboardingViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val homeRole = FakeHomeRoleRepository(isHomeAppOnDevice = false)
    private val preferences = FakeOnboardingPreferences()

    private fun viewModel() = OnboardingViewModel(homeRole, preferences)

    @Test
    fun aFreshInstallStartsOnTheWelcomeScreen() = runTest {
        viewModel().loadedUiState().test {
            assertEquals(OnboardingUiState.Welcome(), awaitItem())
        }
    }

    @Test
    fun grantingTheRoleLeadsToReadyAndTheScreenIsThenDone() = runTest {
        val viewModel = viewModel()
        viewModel.loadedUiState().test {
            assertEquals(OnboardingUiState.Welcome(), awaitItem())

            homeRole.isHomeAppOnDevice = true
            viewModel.onEvent(OnboardingEvent.HomeRoleRequestAnswered)
            assertEquals(OnboardingUiState.Ready, awaitItem())

            viewModel.onEvent(OnboardingEvent.ReadyPassed)
            assertEquals(OnboardingUiState.Settings, awaitItem())
        }
    }

    @Test
    fun declinedOnceTheWelcomeScreenSaysItCanBeDoneLater() = runTest {
        val viewModel = viewModel()
        viewModel.loadedUiState().test {
            assertEquals(OnboardingUiState.Welcome(), awaitItem())

            viewModel.onEvent(OnboardingEvent.HomeRoleRequestAnswered)

            assertEquals(OnboardingUiState.Welcome(roleWasDeclined = true), awaitItem())
        }
    }

    @Test
    fun declinedTwiceTheButtonLeadsToTheSystemHomeAppScreen() = runTest {
        val viewModel = viewModel()
        viewModel.loadedUiState().test {
            assertEquals(OnboardingUiState.Welcome(), awaitItem())

            viewModel.onEvent(OnboardingEvent.HomeRoleRequestAnswered)
            awaitItem()
            viewModel.onEvent(OnboardingEvent.HomeRoleRequestAnswered)

            assertEquals(
                OnboardingUiState.Welcome(roleWasDeclined = true, opensHomeSettings = true),
                awaitItem(),
            )
        }
    }

    @Test
    fun losingTheRoleOnResumeLeadsToHomeNotBackToWelcome() = runTest {
        homeRole.isHomeAppOnDevice = true
        homeRole.refresh()
        val viewModel = viewModel()
        viewModel.loadedUiState().test {
            assertEquals(OnboardingUiState.Ready, awaitItem())

            homeRole.isHomeAppOnDevice = false
            viewModel.refreshHomeRole()

            assertEquals(OnboardingUiState.Settings, awaitItem())
        }
    }

    @Test
    fun grantingTheRoleInSystemSettingsShowsReadyOnce() = runTest {
        val viewModel = viewModel()
        viewModel.loadedUiState().test {
            assertEquals(OnboardingUiState.Welcome(), awaitItem())

            // The user picks DastLauncher in the system's settings, so nothing reports an answer here.
            homeRole.isHomeAppOnDevice = true
            viewModel.refreshHomeRole()
            assertEquals(OnboardingUiState.Ready, awaitItem())

            viewModel.onEvent(OnboardingEvent.ReadyPassed)
            assertEquals(OnboardingUiState.Settings, awaitItem())

            viewModel.refreshHomeRole()
            expectNoEvents()
        }
    }

    @Test
    fun aFinishedFirstRunGoesStraightToSettingsWithoutTheRole() = runTest {
        val finished = OnboardingViewModel(homeRole, FakeOnboardingPreferences(finished = true))

        finished.loadedUiState().test {
            assertEquals(OnboardingUiState.Settings, awaitItem())
        }
    }

    /** The Ready screen stays until it is passed, so the event for that must find it still on screen. */
    @Test
    fun onlyTheReadyScreenFinishesOnboarding() = runTest {
        val viewModel = viewModel()
        viewModel.loadedUiState().test {
            assertEquals(OnboardingUiState.Welcome(), awaitItem())

            viewModel.onEvent(OnboardingEvent.ReadyPassed)

            assertFalse(preferences.isFinishedNow)
        }
    }

    @Test
    fun pickFavouritesOpensThePickerAndBackReturnsToReady() = runTest {
        homeRole.isHomeAppOnDevice = true
        homeRole.refresh()
        val viewModel = viewModel()
        viewModel.loadedUiState().test {
            assertEquals(OnboardingUiState.Ready, awaitItem())

            viewModel.onEvent(OnboardingEvent.PickFavouritesRequested)
            assertEquals(OnboardingUiState.Picker, awaitItem())

            viewModel.onEvent(OnboardingEvent.PickerDismissed)
            assertEquals(OnboardingUiState.Ready, awaitItem())
        }
        assertFalse(preferences.isFinishedNow)
    }

    @Test
    fun doneInThePickerFinishesTheFirstRun() = runTest {
        homeRole.isHomeAppOnDevice = true
        homeRole.refresh()
        val viewModel = viewModel()
        viewModel.loadedUiState().test {
            assertEquals(OnboardingUiState.Ready, awaitItem())

            viewModel.onEvent(OnboardingEvent.PickFavouritesRequested)
            assertEquals(OnboardingUiState.Picker, awaitItem())

            viewModel.onEvent(OnboardingEvent.ReadyPassed)
            assertEquals(OnboardingUiState.Settings, awaitItem())
        }
        assertTrue(preferences.isFinishedNow)
    }

    @Test
    fun aWrittenRestoreEndsTheFirstRunFromTheWelcomeScreen() = runTest {
        val viewModel = viewModel()
        viewModel.loadedUiState().test {
            assertEquals(OnboardingUiState.Welcome(), awaitItem())

            viewModel.onEvent(OnboardingEvent.RestoreRequested)
            assertEquals(OnboardingUiState.Welcome(restoring = true), awaitItem())

            viewModel.onEvent(OnboardingEvent.RestoreFinished)
            assertEquals(OnboardingUiState.Settings, awaitItem())
        }
        assertTrue(preferences.isFinishedNow)
    }

    @Test
    fun aStoppedRestoreLeavesTheWelcomeScreenWithItsLine() = runTest {
        val viewModel = viewModel()
        viewModel.loadedUiState().test {
            assertEquals(OnboardingUiState.Welcome(), awaitItem())

            viewModel.onEvent(OnboardingEvent.RestoreRequested)
            awaitItem()
            viewModel.onEvent(OnboardingEvent.RestoreStopped)

            assertEquals(OnboardingUiState.Welcome(restoreStopped = true), awaitItem())

            // The next attempt takes the line away and waits for its file.
            viewModel.onEvent(OnboardingEvent.RestoreRequested)
            assertEquals(OnboardingUiState.Welcome(restoring = true), awaitItem())
        }
        assertFalse(preferences.isFinishedNow)
    }

    // Whether the initial Loading value reaches the collector depends on dispatch timing, so the tests skip it.
    private fun OnboardingViewModel.loadedUiState() =
        uiState.filterNot { it == OnboardingUiState.Loading }
}
