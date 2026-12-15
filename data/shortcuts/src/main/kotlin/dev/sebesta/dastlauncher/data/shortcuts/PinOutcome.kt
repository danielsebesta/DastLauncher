package dev.sebesta.dastlauncher.data.shortcuts

/** What [PinRequestSession.confirm] did. */
sealed interface PinOutcome {
    /** The system accepted the shortcut and it is a favourite now; close the screen. */
    data object ShortcutAdded : PinOutcome

    /** The system bound the widget and it is placed on home; close the screen. */
    data object WidgetAdded : PinOutcome

    /**
     * The widget is bound but its provider runs a configure screen first (widgets spec rule 21): the screen opens
     * that screen for [appWidgetId] and the caller reports back when it returns.
     */
    data class WidgetNeedsConfiguration(val appWidgetId: Int) : PinOutcome

    /** Nothing was accepted; the sheet now says why. */
    data object NotAdded : PinOutcome
}
