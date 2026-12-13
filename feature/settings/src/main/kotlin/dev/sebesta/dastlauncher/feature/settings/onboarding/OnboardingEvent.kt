package dev.sebesta.dastlauncher.feature.settings.onboarding

import dev.sebesta.dastlauncher.core.model.ThumbSide

internal sealed interface OnboardingEvent {
    data class ChooseThumbSide(val side: ThumbSide) : OnboardingEvent

    data class SetAsHome(val roleDialogAvailable: Boolean) : OnboardingEvent

    data object LookAroundFirst : OnboardingEvent

    data object NotNow : OnboardingEvent

    /** Dialog returned. False covers both denying and dismissing; either way the role was not granted. */
    data class HomeRoleRequestReturned(val holdsHomeRole: Boolean) : OnboardingEvent

    data class DefaultHomeAppReturned(val holdsHomeRole: Boolean) : OnboardingEvent

    data object PickFavourites : OnboardingEvent

    data object FavouritesFinished : OnboardingEvent

    data object RestoreFromBackup : OnboardingEvent

    data object ImportFinished : OnboardingEvent

    data object ImportCancelled : OnboardingEvent

    data object OpenFilePicker : OnboardingEvent

    data object FilePickerFinished : OnboardingEvent

    data object StartEmpty : OnboardingEvent

    data object HomePressed : OnboardingEvent

    data class Resumed(val holdsHomeRole: Boolean) : OnboardingEvent

    data object OpenLauncherIcon : OnboardingEvent

    data class OpenSettings(val route: SettingsRoute) : OnboardingEvent

    data object OpenHomeScreenApp : OnboardingEvent

    /** Reset restores setting defaults. It does not clear the onboarding-finished flag. */
    data object SettingsReset : OnboardingEvent
}
