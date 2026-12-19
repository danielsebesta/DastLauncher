package dev.sebesta.dastlauncher.home

import dev.sebesta.dastlauncher.data.homerole.HomeRoleRepository
import dev.sebesta.dastlauncher.feature.settings.onboarding.ui.OnboardingPreferences
import kotlinx.coroutines.flow.first
import javax.inject.Inject

internal class FirstRunGate @Inject constructor(
    private val homeRole: HomeRoleRepository,
    private val preferences: OnboardingPreferences,
) {
    suspend fun readyIsPending(): Boolean {
        homeRole.refresh()
        return homeRole.isHomeApp.first() && !preferences.isFinished.first()
    }

    suspend fun homePressed() {
        if (readyIsPending()) preferences.markFinished()
    }
}
