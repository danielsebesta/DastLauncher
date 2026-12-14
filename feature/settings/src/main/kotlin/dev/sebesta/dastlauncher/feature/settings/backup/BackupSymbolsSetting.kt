package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.data.backup.BackupSettings
import dev.sebesta.dastlauncher.data.backup.SettingKey

/** Whether these settings ask for the bundled Material Symbols; a file without the flag holds the off default. */
internal fun BackupSettings.materialSymbolsDefault(): Boolean = flags[SettingKey.MATERIAL_SYMBOLS_DEFAULT] ?: false
