package dev.sebesta.dastlauncher.feature.glance.domain

/**
 * Why the battery is in the slot.
 * [Percent] is the calm reading used when the mode is [BatteryMode.Always] and no alert applies.
 */
internal enum class BatteryCondition {
    Charging,
    Low,
    Saver,
    Percent,
}
