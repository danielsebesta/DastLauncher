package dev.sebesta.dastlauncher.data.shortcuts

sealed interface PinAccept {
    data object Accepted : PinAccept

    data class Configure(val appWidgetId: Int) : PinAccept

    data object Refused : PinAccept
}
