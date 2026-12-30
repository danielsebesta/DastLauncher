package dev.sebesta.dastlauncher.feature.settings.backup

internal sealed interface BackupNotice {
    data class Exported(val fileName: String) : BackupNotice

    data object ExportFailed : BackupNotice

    data object PickerMissing : BackupNotice

    data object SettingsReset : BackupNotice

    data object ResetFailed : BackupNotice

    data object UndoFailed : BackupNotice
}
