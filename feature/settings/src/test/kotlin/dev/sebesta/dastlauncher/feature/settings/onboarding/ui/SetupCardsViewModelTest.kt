package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SetupCardsViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun noCardShowsBeforeTheDismissedCardsAreRead() {
        val state = SetupCardsViewModel(FakeOnboardingPreferences()).uiState.value

        assertEquals(emptyList<SetupCard>(), state.cards)
        assertFalse(state.loaded)
    }

    @Test
    fun allCardsShowOnceNothingIsDismissed() = runTest {
        val viewModel = cards(FakeOnboardingPreferences())

        assertEquals(SetupCard.entries, viewModel.uiState.value.cards)
        assertTrue(viewModel.uiState.value.loaded)
    }

    @Test
    fun aDismissedCardNeverShowsOnTheWayIn() = runTest {
        val preferences = FakeOnboardingPreferences()
        preferences.dismissSetupCard(SetupCard.Customisation)
        val viewModel = SetupCardsViewModel(preferences)
        val seen = mutableListOf<List<SetupCard>>()
        backgroundScope.launch { viewModel.uiState.collect { seen += it.cards } }
        advanceUntilIdle()

        assertTrue(seen.none { SetupCard.Customisation in it })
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

    private fun TestScope.cards(preferences: OnboardingPreferences): SetupCardsViewModel {
        val viewModel = SetupCardsViewModel(preferences)
        backgroundScope.launch { viewModel.uiState.collect {} }
        advanceUntilIdle()
        return viewModel
    }
}
