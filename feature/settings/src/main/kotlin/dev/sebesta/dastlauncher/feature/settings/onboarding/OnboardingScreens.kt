package dev.sebesta.dastlauncher.feature.settings.onboarding

import dev.sebesta.dastlauncher.core.model.ThumbSide

internal fun readyState(context: OnboardingContext): OnboardingState = OnboardingState.Ready(
    context.withRole(
        holdsHomeRole = true,
        consecutiveDeclines = 0,
        laterFromSettings = false,
    ).copy(
        notHomeCardVisible = false,
        settingsPlace = SettingsPlace.Root,
    ),
)

internal fun browsingState(context: OnboardingContext, cardVisible: Boolean): OnboardingState =
    OnboardingState.Browsing(
        context.withRole(holdsHomeRole = false).copy(notHomeCardVisible = cardVisible),
    )

internal fun homeState(context: OnboardingContext): OnboardingState = OnboardingState.Home(
    context.withRole(holdsHomeRole = true).copy(
        notHomeCardVisible = false,
        settingsPlace = SettingsPlace.Root,
        discardTransferredData = false,
    ),
)

internal fun settingsState(context: OnboardingContext, behind: OnboardingStep): OnboardingState.Settings =
    OnboardingState.Settings(
        context = context.copy(settingsPlace = SettingsPlace.Root),
        behind = behind,
    )

internal fun fallbackBehind(context: OnboardingContext): OnboardingStep = if (context.role.holdsHomeRole) {
    OnboardingStep.Home
} else {
    OnboardingStep.Browsing
}

internal fun OnboardingStep.keepsPlaceOnHome(): Boolean = this == OnboardingStep.HomeRoleRequest ||
    this == OnboardingStep.DefaultHomeApp ||
    this == OnboardingStep.FilePicker

internal fun OnboardingState.withThumb(side: ThumbSide): OnboardingState = mapContext { it.copy(thumbSide = side) }

internal fun OnboardingState.mapContext(transform: (OnboardingContext) -> OnboardingContext): OnboardingState =
    when (this) {
        is OnboardingState.Welcome -> copy(context = transform(context))
        is OnboardingState.Browsing -> copy(context = transform(context))
        is OnboardingState.Ready -> copy(context = transform(context))
        is OnboardingState.Home -> copy(context = transform(context))
        is OnboardingState.Settings -> copy(context = transform(context))
        is OnboardingState.Handoff -> copy(context = transform(context))
    }
