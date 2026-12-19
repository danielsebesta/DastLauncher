package dev.sebesta.dastlauncher.feature.glance

internal interface GlanceSlotRule {
    fun slotAt(nowMillis: Long): GlanceSlot?
}
