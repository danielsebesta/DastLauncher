package dev.sebesta.dastlauncher.feature.settings.onboarding

import dev.sebesta.dastlauncher.core.model.ThumbSide

internal data class OnboardingContext(
    val thumbSide: ThumbSide = ThumbSide.Right,
    val role: RoleProgress = RoleProgress(),
    val notHomeCardVisible: Boolean = false,
    val settingsPlace: SettingsPlace = SettingsPlace.Root,
    val discardTransferredData: Boolean = false,
)

internal fun OnboardingContext.withRole(
    holdsHomeRole: Boolean = role.holdsHomeRole,
    onboardingFinished: Boolean = role.onboardingFinished,
    consecutiveDeclines: Int = role.consecutiveDeclines,
    laterFromSettings: Boolean = role.laterFromSettings,
): OnboardingContext = copy(
    role = RoleProgress(
        holdsHomeRole = holdsHomeRole,
        onboardingFinished = onboardingFinished,
        consecutiveDeclines = consecutiveDeclines,
        laterFromSettings = laterFromSettings,
    ),
)
