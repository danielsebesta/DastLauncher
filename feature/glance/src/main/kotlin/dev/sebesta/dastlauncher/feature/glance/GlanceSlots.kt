package dev.sebesta.dastlauncher.feature.glance

internal interface GlanceSlots {
    fun slotAt(nowMillis: Long): GlanceSlot?

    fun eventAt(nowMillis: Long): GlanceSlot.CalendarEvent?
}
