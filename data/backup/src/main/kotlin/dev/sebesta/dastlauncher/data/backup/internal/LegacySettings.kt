package dev.sebesta.dastlauncher.data.backup.internal

import dev.sebesta.dastlauncher.data.backup.BackupSettings
import dev.sebesta.dastlauncher.data.backup.SettingKey

internal fun BackupSettings.migrateLegacyDim(numbers: MutableMap<String, Int>) {
    if (SettingKey.HOME_DIM_PERCENT in this.numbers) return
    val legacy = this.numbers[SettingKey.LEGACY_WALLPAPER_DIM_PERCENT] ?: return
    numbers[SettingKey.HOME_DIM_PERCENT] = legacy.coerceIn(0, HOME_DIM_MAX)
}

internal fun BackupSettings.migrateLegacyRailSize(numbers: MutableMap<String, Int>) {
    if (SettingKey.RAIL_LETTER_SP in this.numbers) return
    val legacy = this.choices[SettingKey.LEGACY_RAIL_SIZE] ?: return
    val named = LEGACY_RAIL_SIZES[legacy] ?: return
    numbers[SettingKey.RAIL_LETTER_SP] = named
    if (SettingKey.RAIL_SPACING_PERCENT !in this.numbers) {
        numbers[SettingKey.RAIL_SPACING_PERCENT] = RAIL_SPACING_FULL_PERCENT
    }
}

private val LEGACY_RAIL_SIZES: Map<String, Int> = mapOf("compact" to 15, "large" to 23)
