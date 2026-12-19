package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import kotlinx.coroutines.flow.Flow

interface OnboardingPreferences {
    val isFinished: Flow<Boolean>

    fun markFinished()

    val dismissedSetupCards: Flow<Set<SetupCard>>

    fun dismissSetupCard(card: SetupCard)
}
