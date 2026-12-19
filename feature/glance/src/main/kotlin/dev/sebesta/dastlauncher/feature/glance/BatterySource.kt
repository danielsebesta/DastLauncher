package dev.sebesta.dastlauncher.feature.glance

internal interface BatterySource {
    fun snapshot(): BatterySnapshot?
}

internal data class BatterySnapshot(
    val percent: Int,
    val isCharging: Boolean,
    val isPowerSave: Boolean,
)
