package dev.sebesta.dastlauncher.feature.glance

import javax.inject.Inject

/**
 * The battery, on its Smart default: charging, low, or saving power. A healthy battery at rest says nothing, so the
 * line collapses instead of reporting a number the user never asked for (spec 2.3, item 3).
 */
internal class BatterySlotRule @Inject constructor(
    private val battery: BatterySource,
) : GlanceSlotRule {
    override fun slotAt(nowMillis: Long): GlanceSlot? {
        val snapshot = battery.snapshot() ?: return null
        val kind = when {
            snapshot.isCharging -> GlanceSlot.Battery.Kind.Charging
            snapshot.percent <= LOW_PERCENT -> GlanceSlot.Battery.Kind.Low
            snapshot.isPowerSave -> GlanceSlot.Battery.Kind.Saver
            else -> return null
        }
        return GlanceSlot.Battery(percent = snapshot.percent, kind = kind)
    }

    private companion object {
        const val LOW_PERCENT = 20
    }
}
