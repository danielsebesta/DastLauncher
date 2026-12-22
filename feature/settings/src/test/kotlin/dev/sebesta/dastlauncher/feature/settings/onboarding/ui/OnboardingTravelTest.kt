package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class OnboardingTravelTest {
    private val welcome = OnboardingUiState.Welcome()

    @Test
    fun `steps move forwards and come back the other way`() {
        assertEquals(1, onboardingTravel(welcome, OnboardingUiState.Ready))
        assertEquals(1, onboardingTravel(OnboardingUiState.Ready, OnboardingUiState.Picker))
        assertEquals(-1, onboardingTravel(OnboardingUiState.Picker, OnboardingUiState.Ready))
    }

    @Test
    fun `loading and settings appear without motion`() {
        assertEquals(0, onboardingTravel(OnboardingUiState.Loading, welcome))
        assertEquals(0, onboardingTravel(OnboardingUiState.Ready, OnboardingUiState.Settings))
    }

    @Test
    fun `a change within the welcome step stays still`() {
        assertEquals(0, onboardingTravel(welcome, welcome.copy(roleWasDeclined = true)))
    }
}
