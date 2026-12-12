package dev.sebesta.dastlauncher.feature.glance

/** Opens the app a header tap is bound to (glance spec 2.2). */
internal interface GlanceLauncher {
    /** The clock app at its alarms, or the app the user bound to the clock. */
    fun openClock()

    /** The calendar at today, or the app the user bound to the date. */
    fun openCalendar(nowMillis: Long)

    /** Whatever the slot shows: the next event, the ringing alarm, or Settings > Battery. */
    fun openSlot(slot: GlanceSlot)
}
