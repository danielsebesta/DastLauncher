package dev.sebesta.dastlauncher.feature.glance

/** Evaluates the adaptive slot's rules for the moment it is called (glance spec 2.3). */
internal interface GlanceSlots {
    /** The item the header shows now, or null when no rule qualifies and the line collapses. */
    fun slotAt(nowMillis: Long): GlanceSlot?
}
