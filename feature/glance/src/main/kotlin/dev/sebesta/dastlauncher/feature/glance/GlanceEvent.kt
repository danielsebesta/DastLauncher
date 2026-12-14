package dev.sebesta.dastlauncher.feature.glance

/** What a tap or long-press on the header asks for, one per line it can land on (glance spec 2.2). */
sealed interface GlanceEvent {
    /** Opens the clock app at its alarms, or the app the user bound to the clock. */
    data object ClockTapped : GlanceEvent

    /** Opens the calendar app at today, or the app the user bound to the date. */
    data object DateTapped : GlanceEvent

    /** Opens whatever the adaptive slot shows: the next event, the alarm, or Settings > Battery. */
    data object SlotTapped : GlanceEvent

    /** Hides the media card when it shows, or shows it again when the user hid it from the header. */
    data object MediaVisibilityToggled : GlanceEvent

    /** Long-press on header text opens the glance / home menu sheet (glance spec rule 11). */
    data object HeaderLongPressed : GlanceEvent

    /** The glance / home menu sheet was dismissed. */
    data object MenuDismissed : GlanceEvent

    /** Calendar row in the menu sheet: persists [GlancePreferences.nextEvent]. */
    data class NextEventChanged(val enabled: Boolean) : GlanceEvent

    /**
     * Battery-percentage row in the menu sheet: on → [dev.sebesta.dastlauncher.feature.glance.domain.BatteryMode.Always],
     * off → Smart (adaptive default).
     */
    data class BatteryPercentageChanged(val enabled: Boolean) : GlanceEvent

    data class ClockStyleChanged(val style: GlanceClockStyle) : GlanceEvent

    /**
     * The system dialog that tapping the calendar prompt opened has closed. Granting it shows the next event;
     * denying it hides the prompt.
     */
    data class CalendarPermissionAnswered(val granted: Boolean) : GlanceEvent

    /** The header came back to the foreground, so the calendar permission is read again. */
    data object Resumed : GlanceEvent
}
