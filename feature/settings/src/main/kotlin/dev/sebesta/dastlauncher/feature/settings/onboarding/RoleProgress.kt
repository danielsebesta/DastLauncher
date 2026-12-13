package dev.sebesta.dastlauncher.feature.settings.onboarding

internal data class RoleProgress(
    val holdsHomeRole: Boolean = false,
    val onboardingFinished: Boolean = false,
    val consecutiveDeclines: Int = 0,
    val laterFromSettings: Boolean = false,
)
