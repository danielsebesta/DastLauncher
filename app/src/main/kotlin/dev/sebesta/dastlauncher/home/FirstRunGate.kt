package dev.sebesta.dastlauncher.home

import dev.sebesta.dastlauncher.data.homerole.HomeRoleRepository
import dev.sebesta.dastlauncher.feature.settings.onboarding.ui.OnboardingPreferences
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/**
 * What home needs to know about the first run: whether the Ready screen is due, because DastLauncher became the home
 * app before onboarding was finished (onboarding spec rule 8). The screens themselves live in the settings activity.
 */
internal class FirstRunGate @Inject constructor(
    private val homeRole: HomeRoleRepository,
    private val preferences: OnboardingPreferences,
) {
    suspend fun readyIsPending(): Boolean {
        homeRole.refresh()
        return homeRole.isHomeApp.first() && !preferences.isFinished.first()
    }

    /** Pressing Home while the Ready screen is open counts as "Start empty" (rule 7). */
    suspend fun homePressed() {
        if (readyIsPending()) preferences.markFinished()
    }
}
