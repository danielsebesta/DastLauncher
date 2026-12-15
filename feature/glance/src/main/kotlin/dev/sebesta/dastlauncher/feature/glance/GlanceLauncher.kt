package dev.sebesta.dastlauncher.feature.glance

/** Opens the app a header tap is bound to (glance spec 2.2). */
internal interface GlanceLauncher {
    /** Runs one configured tap action; actions the home surface owns start nothing here. */
    fun openTap(action: GlanceTapAction, nowMillis: Long)

    /** Whatever the slot shows: the next event, the ringing alarm, or Settings > Battery. */
    fun openSlot(slot: GlanceSlot)
}
