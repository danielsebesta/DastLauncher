package dev.sebesta.dastlauncher.feature.glance.domain

internal data class BatteryState(
    val percent: Int,
    val power: PowerConnection,
    val saver: Boolean,
)
