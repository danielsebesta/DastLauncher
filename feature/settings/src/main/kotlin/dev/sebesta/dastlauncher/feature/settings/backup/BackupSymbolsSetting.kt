package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.data.backup.BackupSettings
import dev.sebesta.dastlauncher.data.backup.SettingKey

internal fun BackupSettings.materialSymbolsDefault(): Boolean = flags[SettingKey.MATERIAL_SYMBOLS_DEFAULT] ?: false
