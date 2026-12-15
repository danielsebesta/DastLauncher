package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.data.backup.BackupSettings
import dev.sebesta.dastlauncher.data.backup.SettingKey
import dev.sebesta.dastlauncher.feature.glance.domain.BatteryMode

/**
 * The translation between the live glance battery mode and its backup choice. The glance preferences persist
 * the mode under the enum name; the wire names are the stable backup keys, so a renamed mode never rewrites
 * files. A file without the choice, or with a value this version does not know, reads as Smart.
 */
internal object GlanceBatteryBackupMapping {
    /** The wire name [mode] travels under. */
    fun toWire(mode: BatteryMode): String = when (mode) {
        BatteryMode.Smart -> SettingKey.BATTERY_SMART
        BatteryMode.Always -> SettingKey.BATTERY_ALWAYS
        BatteryMode.Off -> SettingKey.BATTERY_OFF
    }

    /** The mode the wire choice in [settings] names; anything unrecognised is Smart. */
    fun fromWire(settings: BackupSettings): BatteryMode = when (
        settings.choices[SettingKey.GLANCE_BATTERY]
    ) {
        SettingKey.BATTERY_ALWAYS -> BatteryMode.Always
        SettingKey.BATTERY_OFF -> BatteryMode.Off
        else -> BatteryMode.Smart
    }
}
