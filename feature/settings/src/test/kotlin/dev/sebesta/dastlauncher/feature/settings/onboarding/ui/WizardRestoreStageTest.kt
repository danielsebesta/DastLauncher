package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import dev.sebesta.dastlauncher.feature.settings.backup.BackupEvent
import dev.sebesta.dastlauncher.feature.settings.backup.BackupPreviewData
import dev.sebesta.dastlauncher.feature.settings.backup.BackupRefusal
import dev.sebesta.dastlauncher.feature.settings.backup.BackupStep
import org.junit.Assert.assertEquals
import org.junit.Test

class WizardRestoreStageTest {
    private val importing = WizardRestoreStage.Importing
    private val report = BackupPreviewData.done.step
    private val emptyReport = BackupStep.Done(BackupPreviewData.emptyReport)
    private val summary = BackupPreviewData.confirm.step
    private val undoing = importing.on(report, BackupEvent.UndoImportRequested)

    @Test
    fun onlyClosingAChangedReportAcceptsTheImport() {
        assertEquals(WizardRestoreStage.Restored, importing.on(report, BackupEvent.Dismissed))
        assertEquals(WizardRestoreStage.Stopped, importing.on(emptyReport, BackupEvent.Dismissed))
        assertEquals(WizardRestoreStage.Stopped, importing.on(summary, BackupEvent.RestoreCancelled))
    }

    @Test
    fun undoWaitsForItsOwnReportAndLeavesTheGuideAtOrigin() {
        assertEquals(WizardRestoreStage.Undoing, undoing)
        val confirmed = undoing.on(summary, BackupEvent.RestoreConfirmed)
        assertEquals(WizardRestoreStage.Undoing, confirmed)
        val stopped = confirmed.on(report, BackupEvent.Dismissed)
        assertEquals(WizardRestoreStage.Stopped, stopped)
        assertEquals(stopped, stopped.on(report, BackupEvent.Dismissed))
    }

    @Test
    fun cancellingUndoKeepsTheOriginalImport() {
        val restored = undoing.on(summary, BackupEvent.RestoreCancelled)
        assertEquals(WizardRestoreStage.Restored, restored)
        assertEquals(restored, restored.on(BackupStep.Idle, BackupEvent.Dismissed))
    }

    @Test
    fun anUndoThatFailedOrChangedNothingKeepsTheOriginalImport() {
        val failed = BackupStep.Refused(BackupRefusal.RESTORE_FAILED)
        assertEquals(WizardRestoreStage.Restored, undoing.on(failed, BackupEvent.Dismissed))
        assertEquals(WizardRestoreStage.Restored, undoing.on(emptyReport, BackupEvent.Dismissed))
        assertEquals(WizardRestoreStage.Stopped, importing.on(failed, BackupEvent.Dismissed))
    }

    @Test
    fun cancellingThePickerAfterAnUnreadableUndoCopyStillKeepsTheImport() {
        val unreadable = BackupStep.Refused(BackupRefusal.READ_FAILED)
        val replacing = undoing.on(unreadable, BackupEvent.ChooseAnotherFileRequested)
        assertEquals(WizardRestoreStage.Restored, replacing.on(BackupStep.Idle, BackupEvent.ImportCancelled))
        assertEquals(WizardRestoreStage.Restored, replacing.on(report, BackupEvent.Dismissed))
    }

    @Test
    fun undoingTheUndoAcceptsTheImportOnlyWhenItsReportCloses() {
        val redo = undoing.on(report, BackupEvent.UndoImportRequested)
        assertEquals(WizardRestoreStage.Importing, redo)
        assertEquals(WizardRestoreStage.Restored, redo.on(report, BackupEvent.Dismissed))
        assertEquals(WizardRestoreStage.Stopped, redo.on(summary, BackupEvent.RestoreCancelled))
    }
}
