package dev.sebesta.dastlauncher.feature.glance

internal interface GlanceLauncher {
    fun openTap(action: GlanceTapAction, fallback: GlanceTapAction, nowMillis: Long)

    fun openSlot(slot: GlanceSlot)

    fun openBattery()

    fun openBluetooth()

    fun openOwnAppInfo()

    fun openDoNotDisturb()

    fun openWeather(packageName: String?)

    fun openSteps(sourcePackage: String?)

    fun openStepsAccess()
}
