package dev.sebesta.dastlauncher.feature.settings.backup

/**
 * A line the page shows under its rows. An export has no dialog: it reports in place, and a picker the system
 * cannot show says so there too (settings spec rule 43 and section 3).
 */
internal sealed interface BackupNotice {
    /** The file was written, and the name the save picker was offered it is [fileName]. */
    data class Exported(val fileName: String) : BackupNotice

    /** Writing stopped before the file was whole; nothing on this phone changed. */
    data object ExportFailed : BackupNotice

    /** This phone has no documents UI, so the picker never opened: nothing was read and nothing was written. */
    data object PickerMissing : BackupNotice

    /** Section-4 defaults were restored; Undo is offered for the rest of the session (rule 41). */
    data object SettingsReset : BackupNotice
}
