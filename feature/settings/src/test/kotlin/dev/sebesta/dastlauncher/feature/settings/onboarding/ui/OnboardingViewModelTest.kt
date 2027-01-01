package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import dev.sebesta.dastlauncher.feature.settings.FakeAppVersionSource
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeHomeRoleRepository
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.AccessDecision
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.AccessKind
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.WizardEvent
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.WizardOrigin
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.WizardProgress
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.WizardState
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.WizardStep
import dev.sebesta.dastlauncher.feature.settings.whatsnew.FakeSeenChangelog
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OnboardingViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val access = FakeLauncherAccess()
    private val progress = FakeWizardProgressStore()
    private val seenChangelog = FakeSeenChangelog()

    @Test
    fun aFreshInstallStartsWithTheWelcome() = runTest {
        assertEquals(WizardStep.Welcome, viewModel().wizard().step)
    }

    @Test
    fun aFinishedInstallShowsSettings() = runTest {
        assertEquals(OnboardingUiState.Settings, viewModel(FakeOnboardingPreferences(finished = true)).uiState.value)
    }

    @Test
    fun theWizardGoesOnWhereItWasLeft() = runTest {
        progress.saved = WizardProgress(
            step = WizardStep.Access,
            origin = WizardOrigin.OtherLauncher,
            decisions = mapOf(AccessKind.Calendar to AccessDecision.NotNow),
        )

        val state = viewModel(home = FakeHomeRoleRepository(isHomeAppOnDevice = true)).wizard()

        assertEquals(WizardStep.Access, state.step)
        assertEquals(WizardOrigin.OtherLauncher, state.origin)
        assertTrue(state.access.first { it.kind == AccessKind.Calendar }.settled)
    }

    @Test
    fun becomingHomeInTheSystemUnlocksTheStepOnReturn() = runTest {
        progress.saved = WizardProgress(WizardStep.HomeApp, WizardOrigin.Fresh)
        val home = FakeHomeRoleRepository(isHomeAppOnDevice = false)
        val viewModel = viewModel(home = home)
        assertFalse(viewModel.wizard().canContinue)

        home.isHomeAppOnDevice = true
        viewModel.refresh()
        advanceUntilIdle()

        assertTrue(viewModel.wizard().canContinue)
    }

    @Test
    fun aRefusedRoleIsCounted() = runTest {
        progress.saved = WizardProgress(WizardStep.HomeApp, WizardOrigin.Fresh)
        val viewModel = viewModel()

        repeat(2) {
            viewModel.homeRequestAnswered()
            advanceUntilIdle()
        }

        assertTrue(viewModel.wizard().opensHomeSettings)
    }

    @Test
    fun anAccessGrantedInSettingsShowsAtOnceAndTurnsItsFeatureOn() = runTest {
        val viewModel = viewModel()
        viewModel.onEvent(WizardEvent.AccessWanted(AccessKind.Calendar))

        access.held = setOf(AccessKind.Calendar, AccessKind.Notifications)
        viewModel.refresh()
        advanceUntilIdle()

        assertTrue(viewModel.wizard().access.first { it.kind == AccessKind.Calendar }.granted)
        assertEquals(listOf(AccessKind.Calendar to true), access.switched)
    }

    @Test
    fun puttingAnAccessOffTurnsItsFeatureOff() = runTest {
        val viewModel = viewModel()

        viewModel.onEvent(WizardEvent.AccessPutOff(AccessKind.Bluetooth))
        advanceUntilIdle()

        assertEquals(listOf(AccessKind.Bluetooth to false), access.switched)
    }

    @Test
    fun finishingEndsTheFirstRunWithoutShowingSettingsAndLeavesNoTips() = runTest {
        val preferences = FakeOnboardingPreferences()
        val viewModel = viewModel(preferences)

        viewModel.finish()
        advanceUntilIdle()

        assertTrue(preferences.isFinishedNow)
        assertEquals(SetupCard.entries.toSet(), preferences.dismissedSetupCards.first())
        assertTrue(viewModel.uiState.value is OnboardingUiState.Wizard)
        assertEquals(WizardProgress(), progress.saved)
        assertEquals("a clean install has no news", 6, seenChangelog.version)
    }

    @Test
    fun twoDeclinesStillLeadToTheSettingsAfterARestart() = runTest {
        progress.saved = WizardProgress(WizardStep.HomeApp, WizardOrigin.Fresh, homeDeclines = 2)

        assertTrue(viewModel().wizard().opensHomeSettings)
    }

    @Test
    fun theGuideCanBeOpenedAgainAndClosed() = runTest {
        val viewModel = viewModel(FakeOnboardingPreferences(finished = true))

        viewModel.revisit()
        advanceUntilIdle()
        assertTrue(viewModel.wizard().revisit)
        assertEquals(WizardStep.Welcome, viewModel.wizard().step)

        viewModel.onEvent(WizardEvent.OriginChosen(WizardOrigin.OtherLauncher))
        viewModel.finish()
        advanceUntilIdle()
        assertEquals(OnboardingUiState.Settings, viewModel.uiState.value)
        assertNull("a revisit is not saved", progress.saved.origin)
    }

    private fun OnboardingViewModel.wizard(): WizardState = (uiState.value as OnboardingUiState.Wizard).state

    private fun TestScope.viewModel(
        preferences: OnboardingPreferences = FakeOnboardingPreferences(),
        home: FakeHomeRoleRepository = FakeHomeRoleRepository(isHomeAppOnDevice = false),
    ): OnboardingViewModel {
        val viewModel =
            OnboardingViewModel(home, preferences, progress, access, seenChangelog, FakeAppVersionSource(code = 6))
        backgroundScope.launch { viewModel.uiState.collect {} }
        advanceUntilIdle()
        return viewModel
    }
}
