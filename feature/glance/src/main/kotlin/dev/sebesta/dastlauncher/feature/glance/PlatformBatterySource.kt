package dev.sebesta.dastlauncher.feature.glance

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.PowerManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/** Reads the sticky battery broadcast and Battery Saver, neither of which needs a permission. */
internal class PlatformBatterySource @Inject constructor(
    @ApplicationContext private val context: Context,
) : BatterySource {
    private val powerManager = context.getSystemService(PowerManager::class.java)

    override fun snapshot(): BatterySnapshot? {
        val status = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED)) ?: return null
        val level = status.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = status.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        if (level < 0 || scale <= 0) return null
        val state = status.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val plugged = status.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) != 0
        return BatterySnapshot(
            percent = level * PERCENT_MAX / scale,
            isCharging = plugged ||
                state == BatteryManager.BATTERY_STATUS_CHARGING ||
                state == BatteryManager.BATTERY_STATUS_FULL,
            isPowerSave = powerManager.isPowerSaveMode,
        )
    }

    private companion object {
        const val PERCENT_MAX = 100
    }
}
