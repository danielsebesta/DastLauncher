package dev.sebesta.dastlauncher.setup

sealed interface SetupEvent {
    data object RequestHomeRole : SetupEvent
}
