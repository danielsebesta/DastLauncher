package dev.sebesta.dastlauncher.feature.glance

import dev.sebesta.dastlauncher.feature.glance.domain.BatteryMode
import javax.inject.Inject

/**
 * Battery in the adaptive slot (glance spec 2.3 item 3): Smart shows charging, low, or saver; Always also shows a
 * calm percent when nothing else applies; Off hides the battery entirely.
 */
internal class BatterySlotRule @Inject constructor(
    private val battery: BatterySource,
    private val preferences: GlancePreferences,
) : GlanceSlotRule {
    override fun slotAt(nowMillis: Long): GlanceSlot? {
        val mode = preferences.batteryMode
        if (mode == BatteryMode.Off) return null
        val snapshot = battery.snapshot() ?: return null
        val alertKind = when {
            snapshot.isCharging -> GlanceSlot.Battery.Kind.Charging
            snapshot.percent <= LOW_PERCENT -> GlanceSlot.Battery.Kind.Low
            snapshot.isPowerSave -> GlanceSlot.Battery.Kind.Saver
            else -> null
        }
        return when {
            alertKind != null -> GlanceSlot.Battery(percent = snapshot.percent, kind = alertKind)

            mode == BatteryMode.Always ->
                GlanceSlot.Battery(percent = snapshot.percent, kind = GlanceSlot.Battery.Kind.Percent)

            else -> null
        }
    }

    private companion object {
        const val LOW_PERCENT = 20
    }
}
