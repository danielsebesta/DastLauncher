package dev.sebesta.dastlauncher.feature.glance

internal interface GlanceLauncher {
    fun openTap(action: GlanceTapAction, fallback: GlanceTapAction, nowMillis: Long)

    fun openSlot(slot: GlanceSlot)

    fun openBluetooth()

    fun openOwnAppInfo()

    fun openDoNotDisturb()

    fun openSteps()

    fun openStepsAccess()
}
