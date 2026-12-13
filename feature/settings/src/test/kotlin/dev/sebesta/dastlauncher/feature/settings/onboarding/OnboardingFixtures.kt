package dev.sebesta.dastlauncher.feature.settings.onboarding

import dev.sebesta.dastlauncher.core.model.ThumbSide

internal fun started(
    entry: OnboardingEntry = OnboardingEntry.LauncherIcon,
    holdsHomeRole: Boolean = false,
    onboardingFinished: Boolean = false,
    transferredDataFound: Boolean = false,
    thumbSide: ThumbSide = ThumbSide.Right,
): OnboardingState = OnboardingFlow.start(
    OnboardingInput(
        entry = entry,
        holdsHomeRole = holdsHomeRole,
        onboardingFinished = onboardingFinished,
        transferredDataFound = transferredDataFound,
        thumbSide = thumbSide,
    ),
)

internal fun OnboardingState.askForHome(roleDialogAvailable: Boolean = true): OnboardingState =
    on(OnboardingEvent.SetAsHome(roleDialogAvailable = roleDialogAvailable))

internal fun OnboardingState.roleReturned(holdsHomeRole: Boolean): OnboardingState =
    on(OnboardingEvent.HomeRoleRequestReturned(holdsHomeRole = holdsHomeRole))

internal val welcomeCopy: List<OnboardingStringId> = listOf(
    OnboardingStringId.WelcomeName,
    OnboardingStringId.WelcomePurpose,
    OnboardingStringId.WelcomeNoInternetNoAccount,
    OnboardingStringId.ThumbSideLeft,
    OnboardingStringId.ThumbSideRight,
    OnboardingStringId.SetAsHomeScreen,
    OnboardingStringId.LookAroundFirst,
)

internal val readyCopy: List<OnboardingStringId> = listOf(
    OnboardingStringId.ReadyTitle,
    OnboardingStringId.PickFavourites,
    OnboardingStringId.RestoreFromBackup,
    OnboardingStringId.StartEmpty,
)
