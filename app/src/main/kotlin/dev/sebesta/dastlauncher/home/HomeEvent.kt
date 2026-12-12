package dev.sebesta.dastlauncher.home

sealed interface HomeEvent {
    data object RequestHomeRole : HomeEvent
}
