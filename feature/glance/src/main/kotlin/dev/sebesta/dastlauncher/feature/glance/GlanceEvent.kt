package dev.sebesta.dastlauncher.feature.glance

/** What a tap on the header asks for, one per line it can land on (glance spec 2.2). */
sealed interface GlanceEvent {
    /** Opens the clock app at its alarms, or the app the user bound to the clock. */
    data object ClockTapped : GlanceEvent

    /** Opens the calendar app at today, or the app the user bound to the date. */
    data object DateTapped : GlanceEvent

    /** Opens whatever the adaptive slot shows: the alarm, or Settings > Battery. */
    data object SlotTapped : GlanceEvent
}
