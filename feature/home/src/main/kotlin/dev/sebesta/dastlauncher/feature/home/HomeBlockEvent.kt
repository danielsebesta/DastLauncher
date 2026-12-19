package dev.sebesta.dastlauncher.feature.home

sealed interface HomeBlockEvent : HomeEvent {
    data object MoveRequested : HomeBlockEvent

    data object Done : HomeBlockEvent

    data class Moved(val offsetDp: Int) : HomeBlockEvent

    data object Reset : HomeBlockEvent
}
