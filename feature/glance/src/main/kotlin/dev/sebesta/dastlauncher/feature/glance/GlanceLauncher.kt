package dev.sebesta.dastlauncher.feature.glance

internal interface GlanceLauncher {
    fun openTap(action: GlanceTapAction, nowMillis: Long)

    fun openSlot(slot: GlanceSlot)
}
