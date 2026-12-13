package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import kotlinx.coroutines.flow.Flow

/**
 * What onboarding keeps: whether it has finished, and which setup cards the user dismissed. Nothing else of the
 * first run is stored, because the home role itself is the state every feature reads (rules 1, 8 and 11).
 */
interface OnboardingPreferences {
    val isFinished: Flow<Boolean>

    /** Marks onboarding finished for good: it never shows again, not even after a settings reset (rule 8). */
    fun markFinished()

    /** The setup cards dismissed for good; a dismissed card is never offered again. */
    val dismissedSetupCards: Flow<Set<SetupCard>>

    /** Dismisses one setup card for good. */
    fun dismissSetupCard(card: SetupCard)
}
