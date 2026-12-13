package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SetupCardsViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun allCardsShowAtFirst() = runTest {
        val viewModel = cards(FakeOnboardingPreferences())

        assertEquals(SetupCard.entries, viewModel.uiState.value.cards)
    }

    @Test
    fun dismissingACardHidesOnlyThatCardForGood() = runTest {
        val preferences = FakeOnboardingPreferences()
        val viewModel = cards(preferences)

        viewModel.onEvent(SetupCardsEvent.Dismissed(SetupCard.Features))
        advanceUntilIdle()

        assertEquals(
            listOf(SetupCard.Customisation, SetupCard.AccessibilityNote),
            viewModel.uiState.value.cards,
        )
        // A fresh view model over the same preferences — the next start — still hides it.
        assertEquals(
            listOf(SetupCard.Customisation, SetupCard.AccessibilityNote),
            cards(preferences).uiState.value.cards,
        )
    }

    @Test
    fun openingSettingsDismissesNothing() = runTest {
        val preferences = FakeOnboardingPreferences()
        val viewModel = cards(preferences)

        viewModel.onEvent(SetupCardsEvent.OpenRequested(SetupCard.Customisation))
        advanceUntilIdle()

        assertEquals(SetupCard.entries, viewModel.uiState.value.cards)
    }

    /** The view model with one subscriber, so its `WhileSubscribed` state is live, as it is on screen. */
    private fun TestScope.cards(preferences: OnboardingPreferences): SetupCardsViewModel {
        val viewModel = SetupCardsViewModel(preferences)
        backgroundScope.launch { viewModel.uiState.collect {} }
        advanceUntilIdle()
        return viewModel
    }
}
