package dev.sebesta.dastlauncher.feature.glance

internal interface GlanceSlots {
    fun slotAt(nowMillis: Long): GlanceSlot?
}
