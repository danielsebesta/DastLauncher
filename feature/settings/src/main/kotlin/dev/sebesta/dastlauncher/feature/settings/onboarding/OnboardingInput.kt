package dev.sebesta.dastlauncher.feature.settings.onboarding

import dev.sebesta.dastlauncher.core.model.ThumbSide

internal data class OnboardingInput(
    val entry: OnboardingEntry,
    val holdsHomeRole: Boolean = false,
    val onboardingFinished: Boolean = false,
    val transferredDataFound: Boolean = false,
    val thumbSide: ThumbSide = ThumbSide.Right,
)
