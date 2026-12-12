package dev.sebesta.dastlauncher.core.glance

/**
 * Why the battery is in the slot.
 * [Percent] is the calm reading used when the mode is [BatteryMode.Always] and no alert applies.
 */
enum class BatteryCondition {
    Charging,
    Low,
    Saver,
    Percent,
}
