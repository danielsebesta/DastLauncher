package dev.sebesta.dastlauncher.core.glance

/** Battery snapshot the caller already read. [percent] is the charge from 0 to 100. */
data class BatteryState(
    val percent: Int,
    val power: PowerConnection,
    val saver: Boolean,
)
