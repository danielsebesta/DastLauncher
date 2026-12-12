package dev.sebesta.dastlauncher.feature.glance.domain

/** Battery snapshot the caller already read. [percent] is the charge from 0 to 100. */
internal data class BatteryState(
    val percent: Int,
    val power: PowerConnection,
    val saver: Boolean,
)
