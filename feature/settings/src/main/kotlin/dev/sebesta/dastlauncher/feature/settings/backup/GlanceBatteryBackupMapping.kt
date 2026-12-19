package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.data.backup.BackupSettings
import dev.sebesta.dastlauncher.data.backup.SettingKey
import dev.sebesta.dastlauncher.feature.glance.domain.BatteryMode

internal object GlanceBatteryBackupMapping {
    fun toWire(mode: BatteryMode): String = when (mode) {
        BatteryMode.Smart -> SettingKey.BATTERY_SMART
        BatteryMode.Always -> SettingKey.BATTERY_ALWAYS
        BatteryMode.Off -> SettingKey.BATTERY_OFF
    }

    fun fromWire(settings: BackupSettings): BatteryMode = when (
        settings.choices[SettingKey.GLANCE_BATTERY]
    ) {
        SettingKey.BATTERY_ALWAYS -> BatteryMode.Always
        SettingKey.BATTERY_OFF -> BatteryMode.Off
        else -> BatteryMode.Smart
    }
}
