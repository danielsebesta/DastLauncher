package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.data.apps.SourceBounds

sealed interface HomeEvent {
    /** The rail now selects [entry]: 0 is the home entry, 1 and up are the sections in order. */
    data class RailSelected(val entry: Int) : HomeEvent

    data class RailReleased(val entry: Int) : HomeEvent

    data object RailCancelled : HomeEvent

    /** Back or Home while the list layer is shown. */
    data object ListClosed : HomeEvent

    data object OpenAppListRequested : HomeEvent

    /** The swipe up on empty space, the search button or the "Search" action: the host shows search. */
    data object OpenSearchRequested : HomeEvent

    data class AppLaunchRequested(val app: AppEntry, val bounds: SourceBounds?) : HomeEvent

    data class AppOptionsRequested(val app: AppEntry) : HomeEvent

    data object AppOptionsDismissed : HomeEvent

    data class FavouriteChanged(val app: AppEntry, val favourite: Boolean) : HomeEvent

    data class AppInfoRequested(val app: AppEntry) : HomeEvent

    /** The "Work apps" switch: [paused] is the state the user asks for. */
    data class WorkAppsPausedChanged(val paused: Boolean) : HomeEvent

    /** The private space's Lock or Unlock button: [locked] is the state the user asks for. */
    data class PrivateSpaceLockChanged(val locked: Boolean) : HomeEvent

    /** "Turn on" in the "Work apps are paused" dialog: resume the profile, then open the tapped app. */
    data object PausedPromptConfirmed : HomeEvent

    data object PausedPromptDismissed : HomeEvent

    /** Home came to the foreground. */
    data object Started : HomeEvent

    /** Home left the foreground. */
    data object Stopped : HomeEvent

    data object RetryRequested : HomeEvent

    /** The not-home card's "Set as home": the host shows the system's home-role dialog. */
    data object SetAsHomeRequested : HomeEvent

    /** The not-home card's "Not now": it stays away until the next start. */
    data object NotHomeCardDismissed : HomeEvent

    data object MessageShown : HomeEvent
}
