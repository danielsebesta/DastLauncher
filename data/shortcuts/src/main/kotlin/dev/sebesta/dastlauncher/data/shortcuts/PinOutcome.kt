package dev.sebesta.dastlauncher.data.shortcuts

/** What [PinRequestSession.confirm] did. */
sealed interface PinOutcome {
    /** The system accepted the shortcut and it is a favourite now; close the screen. */
    data object ShortcutAdded : PinOutcome

    /** Nothing was accepted; the sheet now says why. */
    data object NotAdded : PinOutcome
}
