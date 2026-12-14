package dev.sebesta.dastlauncher.feature.home.gesture

/**
 * Asks the system to pull down the notification shade or quick settings. Returns false when the platform refuses or
 * the call is not available, so the caller can show the failure message of the gestures spec rule 41 instead of
 * failing silently.
 */
interface NotificationShadeOpener {
    fun open(): Boolean

    fun openQuickSettings(): Boolean = false
}
