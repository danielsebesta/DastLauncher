package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import dev.sebesta.dastlauncher.feature.settings.backup.BackupEvent
import dev.sebesta.dastlauncher.feature.settings.backup.BackupStep

internal enum class WizardRestoreStage {
    Importing,
    Undoing,
    Replacing,
    Stopped,
    Restored,
    ;

    fun on(step: BackupStep, event: BackupEvent): WizardRestoreStage {
        if (this == Stopped || this == Restored) return this
        val wroteChanges = step is BackupStep.Done && !step.report.wroteNothing
        return when (event) {
            BackupEvent.UndoImportRequested -> undoRequested(wroteChanges)

            BackupEvent.ChooseAnotherFileRequested -> if (this == Undoing) Replacing else this

            BackupEvent.Dismissed -> when {
                !wroteChanges -> unchanged()
                this == Undoing -> Stopped
                else -> Restored
            }

            BackupEvent.ImportCancelled,
            BackupEvent.ImportPasswordCancelled,
            BackupEvent.RestoreCancelled,
            BackupEvent.PickerMissing,
            -> unchanged()

            else -> this
        }
    }

    private fun undoRequested(wroteChanges: Boolean): WizardRestoreStage = when {
        !wroteChanges -> this
        this == Undoing -> Importing
        else -> Undoing
    }

    private fun unchanged(): WizardRestoreStage = if (this == Importing) Stopped else Restored
}
