package dev.sebesta.dastlauncher.feature.home.list

/** Which layer is shown and what the rail is doing to it (home and rail spec rule 49). */
sealed interface ListLayerState {
    /** The favourites and the glance header are shown. */
    data object Home : ListLayerState

    data class Parked(val section: Int) : ListLayerState

    /** The finger is on the rail. A null [section] is the home entry. [before] returns if the touch is cancelled. */
    data class Scrubbing(val section: Int?, val before: ListLayerState) : ListLayerState
}

/** The section the list layer shows, or null while the home layer is shown. */
val ListLayerState.visibleSection: Int?
    get() = when (this) {
        ListLayerState.Home -> null
        is ListLayerState.Parked -> section
        is ListLayerState.Scrubbing -> section
    }

val ListLayerState.isScrubbing: Boolean
    get() = this is ListLayerState.Scrubbing
