package dev.sebesta.dastlauncher.feature.settings.backup

import android.net.Uri
import dev.sebesta.dastlauncher.data.backup.BackupSection

/** What the user does on the backup page, and what the system pickers answer (settings spec rules 43 and 51-56). */
internal sealed interface BackupEvent {
    /** "Export to a file": the host opens the system's save picker. */
    data object ExportRequested : BackupEvent

    /** The save picker returned [uri], the document the export writes into. */
    data class ExportTargetChosen(val uri: Uri) : BackupEvent

    /** The save picker was closed without a document: nothing is written and nothing is said. */
    data object ExportCancelled : BackupEvent

    /**
     * The export password dialog confirmed; [password] is null or empty for a plain file. The view model owns the
     * array and wipes it once the write is done.
     */
    data class ExportPasswordConfirmed(val password: CharArray?) : BackupEvent

    /** The export password dialog was dismissed: the picked document is dropped and nothing is written. */
    data object ExportPasswordCancelled : BackupEvent

    /** The import password dialog confirmed; the view model owns the array and wipes it once it is used. */
    data class ImportPasswordConfirmed(val password: CharArray) : BackupEvent

    /** The import password dialog was dismissed: the file is dropped and nothing changes. */
    data object ImportPasswordCancelled : BackupEvent

    /** "Import from a file": the host opens the system's open picker. */
    data object ImportRequested : BackupEvent

    /** The open picker returned [uri], the file the restore reads. */
    data class ImportSourceChosen(val uri: Uri) : BackupEvent

    /** The open picker was closed without a file: nothing is read and nothing changes. */
    data object ImportCancelled : BackupEvent

    /** A section's box was tapped in the confirmation: the plan is made again without it, or with it. */
    data class SectionToggled(val section: BackupSection) : BackupEvent

    /** "Replace": write the sections the confirmation still has ticked. */
    data object RestoreConfirmed : BackupEvent

    /** "Cancel" in the confirmation: nothing is written. */
    data object RestoreCancelled : BackupEvent

    /** "Choose another file" after a refusal: the host opens the open picker again. */
    data object ChooseAnotherFileRequested : BackupEvent

    /** The refusal, confirmation or report was closed. */
    data object Dismissed : BackupEvent

    /** The line under the rows was read. */
    data object NoticeShown : BackupEvent

    /** The system has no documents UI: the host could not open a picker. */
    data object PickerMissing : BackupEvent

    /** "Reset all settings": the confirmation dialog is showing. */
    data object ResetRequested : BackupEvent

    /** The user confirmed the reset dialog: restore section-4 defaults (rule 41). */
    data object ResetConfirmed : BackupEvent

    /** The reset confirmation was dismissed: nothing changes. */
    data object ResetCancelled : BackupEvent

    /** Undo after a reset, for the rest of the session (rule 41). */
    data object UndoResetRequested : BackupEvent
}
