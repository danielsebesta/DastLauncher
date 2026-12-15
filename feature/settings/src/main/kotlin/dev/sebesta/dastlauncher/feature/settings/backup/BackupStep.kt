package dev.sebesta.dastlauncher.feature.settings.backup

/** Where the backup page is, told apart from the two rows it always shows (settings spec section 3). */
internal sealed interface BackupStep {
    /** Nothing is picked: the export and import rows, and the note about the file. */
    data object Idle : BackupStep

    /** The save picker returned a document and the export is being written into it (rule 43). */
    data object Exporting : BackupStep

    /** The open picker returned a file: it is read and checked, and nothing has changed yet (rules 52-55). */
    data object Reading : BackupStep

    /** The save picker returned a document; the optional password dialog asks before anything is written. */
    data object ExportPassword : BackupStep

    /**
     * An encrypted file waits for its password; [failed] says the last one tried did not open it, so the dialog
     * can say so and ask again. Nothing has changed yet.
     */
    data class ImportPassword(val failed: Boolean) : BackupStep

    /** Nothing changed, and [refusal] says why (rules 52 and 53). */
    data class Refused(val refusal: BackupRefusal) : BackupStep

    /** The file decoded and planned; [summary] is what "Replace" would write (rules 54-56). */
    data class Confirm(val summary: RestoreSummary) : BackupStep

    /** "Replace" was pressed and the plan is being written: there is no way out of this step. */
    data object Applying : BackupStep

    /** The plan was written and [report] says what changed and what was skipped (rules 57-59). */
    data class Done(val report: RestoreReport) : BackupStep

    /** "Reset all settings" confirmation is open; nothing is written until it is confirmed (rule 41). */
    data object ConfirmReset : BackupStep
}
