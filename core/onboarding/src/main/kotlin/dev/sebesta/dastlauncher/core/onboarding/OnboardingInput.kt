package dev.sebesta.dastlauncher.core.onboarding

import dev.sebesta.dastlauncher.core.model.ThumbSide

data class OnboardingInput(
    val entry: OnboardingEntry,
    val holdsHomeRole: Boolean = false,
    val onboardingFinished: Boolean = false,
    val transferredDataFound: Boolean = false,
    val thumbSide: ThumbSide = ThumbSide.Right,
)
