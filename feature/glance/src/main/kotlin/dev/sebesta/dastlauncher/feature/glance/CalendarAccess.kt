package dev.sebesta.dastlauncher.feature.glance

import android.Manifest

/**
 * Whether the header may read the calendar, and whether its prompt may still ask.
 *
 * The permission is asked for only when the user taps the prompt in the header (or a future settings switch turns
 * the next event on), never at startup. Denying it hides the prompt for the rest of the process, like the contacts
 * card in search, because the settings store that would remember the turn-off has not landed yet.
 */
internal interface CalendarAccess {
    /** True while `READ_CALENDAR` is granted, as of the last [refresh]. */
    val granted: Boolean

    /** True while the header may show its "Show next event" prompt: not granted, and not dismissed. */
    val promptVisible: Boolean

    /** Reads the permission again: after the system dialog, or on returning from the device settings. */
    fun refresh()

    /** Hides the prompt for the rest of the process. */
    fun dismissPrompt()

    companion object {
        /** The runtime permission the next event needs; the screen asks for it when the prompt is tapped. */
        const val PERMISSION: String = Manifest.permission.READ_CALENDAR
    }
}
