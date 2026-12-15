package dev.sebesta.dastlauncher.feature.glance

/**
 * What a tap on the clock or the date runs (glance spec section 4, "Clock tap opens" and "Date tap opens").
 *
 * The defaults resolve through the system's own intents rather than a stored component: [OpenClockApp] asks for
 * the clock's alarms screen, [OpenCalendar] for the calendar at today. [OpenSearch] and [LockScreen] are carried
 * out by the home surface around the header, which owns search and the lock service; [Nothing] leaves the tap
 * inert. Private Space apps are never bound (app-index spec rule 56).
 */
sealed interface GlanceTapAction {
    data object Nothing : GlanceTapAction

    /** The system clock app, at its alarms (falling back to its timers screen). */
    data object OpenClockApp : GlanceTapAction

    /** The default calendar app, opened on today. */
    data object OpenCalendar : GlanceTapAction

    /** The home's search surface; the header itself cannot open it. */
    data object OpenSearch : GlanceTapAction

    /** The lock-only accessibility service; the header itself cannot lock the screen. */
    data object LockScreen : GlanceTapAction

    /** A chosen app: [activityName] null opens its launcher activity. */
    data class OpenApp(
        val packageName: String,
        val activityName: String? = null,
    ) : GlanceTapAction

    companion object {
        /** "Clock tap opens" on a fresh install (glance spec section 4). */
        val ClockDefault: GlanceTapAction = OpenClockApp

        /** "Date tap opens" on a fresh install (glance spec section 4). */
        val DateDefault: GlanceTapAction = OpenCalendar
    }
}
