package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import kotlinx.coroutines.flow.Flow

/**
 * The one thing onboarding keeps: whether it has finished. No other part of the first run is stored, because the home
 * role itself is the state every feature reads (rules 1, 8 and 11).
 */
interface OnboardingPreferences {
    val isFinished: Flow<Boolean>

    /** Marks onboarding finished for good: it never shows again, not even after a settings reset (rule 8). */
    fun markFinished()
}
