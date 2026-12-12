package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.feature.home.data.HomeApp
import dev.sebesta.dastlauncher.feature.home.data.SourceBounds

sealed interface HomeEvent {
    /** The rail now selects [entry]: 0 is the home entry, 1 and up are the sections in order. */
    data class RailSelected(val entry: Int) : HomeEvent

    data class RailReleased(val entry: Int) : HomeEvent

    data object RailCancelled : HomeEvent

    /** Back or Home while the list layer is shown. */
    data object ListClosed : HomeEvent

    data object OpenAppListRequested : HomeEvent

    data class AppLaunchRequested(val app: HomeApp, val bounds: SourceBounds?) : HomeEvent

    data class AppOptionsRequested(val app: HomeApp) : HomeEvent

    data object AppOptionsDismissed : HomeEvent

    data class FavouriteChanged(val app: HomeApp, val favourite: Boolean) : HomeEvent

    data class AppInfoRequested(val app: HomeApp) : HomeEvent

    /** Home came to the foreground. */
    data object Started : HomeEvent

    /** Home left the foreground. */
    data object Stopped : HomeEvent

    data object RetryRequested : HomeEvent

    data object MessageShown : HomeEvent
}
