package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.core.model.RailSize
import dev.sebesta.dastlauncher.data.backup.SettingKey

internal object RailSizeBackupMapping {
    fun toWire(size: RailSize): String = when (size) {
        RailSize.Compact -> SettingKey.RAIL_SIZE_COMPACT
        RailSize.Default -> SettingKey.RAIL_SIZE_DEFAULT
        RailSize.Large -> SettingKey.RAIL_SIZE_LARGE
    }

    fun fromWire(wire: String?): RailSize = RailSize.entries.firstOrNull { toWire(it) == wire } ?: RailSize.Default
}
