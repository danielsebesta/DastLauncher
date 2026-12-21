package dev.sebesta.dastlauncher.feature.mediacard

sealed interface MediaCardEvent {
    data object Previous : MediaCardEvent

    data object PlayPause : MediaCardEvent

    data object Next : MediaCardEvent

    data object Stop : MediaCardEvent

    data object OpenSession : MediaCardEvent

    data object Show : MediaCardEvent

    data object Dismiss : MediaCardEvent
}
