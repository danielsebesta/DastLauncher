package dev.sebesta.dastlauncher.feature.glance

/** The battery as the header's slot needs it, read without any permission. */
internal interface BatterySource {
    /** The current state, or null when the system reports none. */
    fun snapshot(): BatterySnapshot?
}

/**
 * @property percent the charge left, from 0 to 100.
 * @property isCharging true while the device is plugged in, charging or full.
 * @property isPowerSave true while Battery Saver is on.
 */
internal data class BatterySnapshot(
    val percent: Int,
    val isCharging: Boolean,
    val isPowerSave: Boolean,
)
