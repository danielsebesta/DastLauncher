package dev.sebesta.dastlauncher.data.shortcuts

/** What the system did with a request the user accepted. */
sealed interface PinAccept {
    /** The system took the request: a shortcut is pinned, a widget is bound to this launcher's host. */
    data object Accepted : PinAccept

    /** A widget whose provider runs a configure screen before the widget can be placed. */
    data class Configure(val appWidgetId: Int) : PinAccept

    /** The request lapsed or the system refused it; nothing is stored. */
    data object Refused : PinAccept
}
