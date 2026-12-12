package dev.sebesta.dastlauncher.feature.home.list

sealed interface ListLayerEvent {
    /** The rail selected a section, or the home entry when [section] is null. */
    data class Selected(val section: Int?) : ListLayerEvent

    data object Released : ListLayerEvent

    data object Cancelled : ListLayerEvent

    /** Back, Home, or Home being stopped. */
    data object Closed : ListLayerEvent

    /** The accessibility action "Open app list". */
    data object OpenedAtFirstSection : ListLayerEvent
}
