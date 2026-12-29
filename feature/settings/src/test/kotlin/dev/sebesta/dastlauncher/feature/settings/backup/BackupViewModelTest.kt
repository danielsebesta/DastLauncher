package dev.sebesta.dastlauncher.feature.settings.backup

import android.net.Uri
import androidx.lifecycle.viewModelScope
import androidx.test.core.app.ApplicationProvider
import app.cash.turbine.test
import dev.sebesta.dastlauncher.core.datastore.SettingsDefaultsReset
import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import dev.sebesta.dastlauncher.data.backup.BackupCodec
import dev.sebesta.dastlauncher.data.backup.BackupReady
import dev.sebesta.dastlauncher.data.backup.BackupSection
import dev.sebesta.dastlauncher.data.backup.DecryptedBackup
import dev.sebesta.dastlauncher.data.backup.EncryptedBackupCodec
import dev.sebesta.dastlauncher.data.backup.InstallOrigin
import dev.sebesta.dastlauncher.data.backup.SettingKey
import dev.sebesta.dastlauncher.feature.settings.backup.fakes.BackupFixtures
import dev.sebesta.dastlauncher.feature.settings.backup.fakes.FakeBackupApplier
import dev.sebesta.dastlauncher.feature.settings.backup.fakes.FakeBackupDocuments
import dev.sebesta.dastlauncher.feature.settings.backup.fakes.FakeExportRequests
import dev.sebesta.dastlauncher.feature.settings.backup.fakes.FakeImportRequests
import dev.sebesta.dastlauncher.feature.settings.backup.fakes.FakeInstallOrigin
import dev.sebesta.dastlauncher.feature.settings.backup.fakes.FakeUndoCopyStore
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BackupViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val exportRequests = FakeExportRequests()
    private val importRequests = FakeImportRequests()
    private val applier = FakeBackupApplier()
    private val documents = FakeBackupDocuments()
    private val installOrigin = FakeInstallOrigin()
    private var undoCopy = FakeUndoCopyStore()

    private val documentUri: Uri = Uri.parse("content://documents/primary:Download/backup.json")

    private val settingsDefaultsReset = FakeSettingsDefaultsReset()

    private var worker: CoroutineDispatcher = mainDispatcherRule.testDispatcher

    private fun viewModel() = BackupViewModel(
        context = ApplicationProvider.getApplicationContext(),
        exportRequests = exportRequests,
        importRequests = importRequests,
        applier = applier,
        documents = documents,
        installOrigin = installOrigin,
        settingsDefaultsReset = settingsDefaultsReset,
        undoCopy = undoCopy,
        worker = worker,
        today = { BackupFixtures.writtenOn },
    )

    private fun exportedBytes(): ByteArray =
        BackupCodec.serialise(BackupCodec.export(BackupFixtures.exportRequest(BackupFixtures.writtenOn)))
            .encodeToByteArray()

    private fun importableViewModel() {
        documents.toRead = exportedBytes()
    }

    @Test
    fun theExportWritesTheCodecDocumentToThePickedUri() = runTest {
        val viewModel = viewModel()

        assertEquals("DastLauncher backup 2026-12-13.json", viewModel.suggestedFileName())
        viewModel.onEvent(BackupEvent.ExportTargetChosen(documentUri))
        assertEquals(BackupStep.ExportPassword, viewModel.uiState.value.step)
        viewModel.onEvent(BackupEvent.ExportPasswordConfirmed(null))
        advanceUntilIdle()

        val read = BackupCodec.parse(documents.written.getValue(documentUri))
        assertTrue("parse returned $read", read is BackupReady)
        val document = (read as BackupReady).document
        assertEquals(SettingKey.THEME_DARK, document.settings.choices[SettingKey.THEME])
        assertEquals(40, document.settings.numbers[SettingKey.HOME_DIM_PERCENT])
        viewModel.uiState.test {
            val state = awaitItem()
            assertEquals(BackupStep.Idle, state.step)
            assertEquals(BackupNotice.Exported("DastLauncher backup 2026-12-13.json"), state.notice)
        }
    }

    @Test
    fun aCancelledExportWritesNothingAndSaysNothing() = runTest {
        val viewModel = viewModel()

        viewModel.suggestedFileName()
        viewModel.onEvent(BackupEvent.ExportCancelled)

        assertTrue(documents.written.isEmpty())
        viewModel.uiState.test {
            val state = awaitItem()
            assertEquals(BackupStep.Idle, state.step)
            assertNull(state.notice)
        }
    }

    @Test
    fun aFailedExportReportsItAndChangesNothing() = runTest {
        documents.writeFailure = IllegalStateException("provider refused")
        val viewModel = viewModel()

        viewModel.suggestedFileName()
        viewModel.onEvent(BackupEvent.ExportTargetChosen(documentUri))
        viewModel.onEvent(BackupEvent.ExportPasswordConfirmed(null))
        advanceUntilIdle()

        viewModel.uiState.test {
            val state = awaitItem()
            assertEquals(BackupStep.Idle, state.step)
            assertEquals(BackupNotice.ExportFailed, state.notice)
        }
    }

    @Test
    fun aCancelledImportReadsNothingAndAppliesNothing() = runTest {
        val viewModel = viewModel()

        viewModel.onEvent(BackupEvent.ImportCancelled)

        assertEquals(0, documents.reads)
        assertTrue(applier.applied.isEmpty())
        assertEquals(BackupStep.Idle, viewModel.uiState.value.step)
    }

    @Test
    fun aMalformedFileIsRefusedAndNothingIsApplied() = runTest {
        documents.toRead = "{ not a backup".encodeToByteArray()
        val viewModel = viewModel()

        viewModel.onEvent(BackupEvent.ImportSourceChosen(documentUri))
        advanceUntilIdle()

        assertEquals(BackupStep.Refused(BackupRefusal.INVALID_FILE), viewModel.uiState.value.step)
        assertTrue(applier.applied.isEmpty())
    }

    @Test
    fun aForeignJsonFileIsRefused() = runTest {
        documents.toRead = """{"formatName": "another app", "formatVersion": 1}""".encodeToByteArray()
        val viewModel = viewModel()

        viewModel.onEvent(BackupEvent.ImportSourceChosen(documentUri))
        advanceUntilIdle()

        assertEquals(BackupStep.Refused(BackupRefusal.WRONG_FORMAT), viewModel.uiState.value.step)
    }

    @Test
    fun aFileOverTheCeilingIsRefused() = runTest {
        documents.toRead = ByteArray(BackupCodec.MAX_DOCUMENT_BYTES + 1)
        val viewModel = viewModel()

        viewModel.onEvent(BackupEvent.ImportSourceChosen(documentUri))
        advanceUntilIdle()

        assertEquals(BackupStep.Refused(BackupRefusal.TOO_LARGE), viewModel.uiState.value.step)
    }

    @Test
    fun anUnreadableFileIsRefused() = runTest {
        documents.readFailure = IllegalStateException("provider refused")
        val viewModel = viewModel()

        viewModel.onEvent(BackupEvent.ImportSourceChosen(documentUri))
        advanceUntilIdle()

        assertEquals(BackupStep.Refused(BackupRefusal.READ_FAILED), viewModel.uiState.value.step)
    }

    @Test
    fun anotherInstallsDataIsRefusedBeforeTheFileIsEvenRead() = runTest {
        installOrigin.current = InstallOrigin.TRANSFERRED
        importableViewModel()
        val viewModel = viewModel()

        viewModel.onEvent(BackupEvent.ImportSourceChosen(documentUri))
        advanceUntilIdle()

        assertEquals(0, documents.reads)
        assertEquals(BackupStep.Refused(BackupRefusal.OTHER_INSTALL), viewModel.uiState.value.step)
        assertTrue(applier.applied.isEmpty())
    }

    @Test
    fun anUnloadedAppIndexRefusesTheImport() = runTest {
        importableViewModel()
        val viewModel = BackupViewModel(
            context = ApplicationProvider.getApplicationContext(),
            exportRequests = exportRequests,
            importRequests = FakeImportRequests(device = BackupFixtures.emptyDevice),
            applier = applier,
            documents = documents,
            installOrigin = installOrigin,
            settingsDefaultsReset = settingsDefaultsReset,
            undoCopy = undoCopy,
            worker = worker,
            today = { BackupFixtures.writtenOn },
        )

        viewModel.onEvent(BackupEvent.ImportSourceChosen(documentUri))
        advanceUntilIdle()

        assertEquals(BackupStep.Refused(BackupRefusal.APP_LIST_NOT_LOADED), viewModel.uiState.value.step)
        assertTrue(applier.applied.isEmpty())
    }

    @Test
    fun nothingIsWrittenUntilTheUserReplaces() = runTest {
        importableViewModel()
        val viewModel = viewModel()

        viewModel.onEvent(BackupEvent.ImportSourceChosen(documentUri))
        advanceUntilIdle()

        val step = viewModel.uiState.value.step
        assertTrue(step is BackupStep.Confirm)
        assertTrue(applier.applied.isEmpty())

        viewModel.onEvent(BackupEvent.RestoreConfirmed)
        advanceUntilIdle()

        assertEquals(1, applier.applied.size)
        val plan = applier.applied.single()
        assertEquals(SettingKey.THEME_DARK, plan.applied.settings?.choices?.get(SettingKey.THEME))
        assertEquals(40, plan.applied.settings?.numbers?.get(SettingKey.HOME_DIM_PERCENT))
        assertTrue(viewModel.uiState.value.step is BackupStep.Done)
    }

    @Test
    fun aCancelledRestoreAppliesNothing() = runTest {
        importableViewModel()
        val viewModel = viewModel()

        viewModel.onEvent(BackupEvent.ImportSourceChosen(documentUri))
        advanceUntilIdle()
        viewModel.onEvent(BackupEvent.RestoreCancelled)

        assertTrue(applier.applied.isEmpty())
        assertEquals(BackupStep.Idle, viewModel.uiState.value.step)
    }

    @Test
    fun cancellingUndoWhileReplanningDoesNotReopenTheConfirmation() = runTest {
        undoCopy = FakeUndoCopyStore(initial = exportedBytes())
        worker = StandardTestDispatcher(mainDispatcherRule.testDispatcher.scheduler)
        val viewModel = viewModel()
        viewModel.onEvent(BackupEvent.UndoImportRequested)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.step is BackupStep.Confirm)

        viewModel.onEvent(BackupEvent.SectionToggled(BackupSection.HIDDEN_APPS))
        viewModel.onEvent(BackupEvent.RestoreCancelled)
        advanceUntilIdle()

        assertEquals(BackupStep.Idle, viewModel.uiState.value.step)
        assertTrue(applier.applied.isEmpty())
    }

    @Test
    fun aClearedSectionIsPlannedWithoutAndNotApplied() = runTest {
        importableViewModel()
        val viewModel = viewModel()

        viewModel.onEvent(BackupEvent.ImportSourceChosen(documentUri))
        advanceUntilIdle()
        viewModel.onEvent(BackupEvent.SectionToggled(BackupSection.HIDDEN_APPS))
        advanceUntilIdle()
        viewModel.onEvent(BackupEvent.RestoreConfirmed)
        advanceUntilIdle()

        val plan = applier.applied.single()
        assertNull(plan.applied.hiddenApps)
        assertEquals(BackupSection.entries.toSet() - BackupSection.HIDDEN_APPS, importRequests.selected)
    }

    @Test
    fun tickingASectionKeepsTheConfirmationOpenWhileThePlanIsUpdated() = runTest {
        importableViewModel()
        val viewModel = viewModel()
        viewModel.onEvent(BackupEvent.ImportSourceChosen(documentUri))
        advanceUntilIdle()

        viewModel.onEvent(BackupEvent.SectionToggled(BackupSection.HIDDEN_APPS))

        val shown = (viewModel.uiState.value.step as BackupStep.Confirm).summary
        assertFalse(BackupSection.HIDDEN_APPS in shown.selectedSections)
        advanceUntilIdle()
        val planned = (viewModel.uiState.value.step as BackupStep.Confirm).summary
        assertFalse(BackupSection.HIDDEN_APPS in planned.selectedSections)
    }

    @Test
    fun theLastClearedSectionStaysSoARestoreAlwaysHasSomethingToWrite() = runTest {
        importableViewModel()
        val viewModel = viewModel()

        viewModel.onEvent(BackupEvent.ImportSourceChosen(documentUri))
        advanceUntilIdle()
        BackupSection.entries.drop(1).forEach { section ->
            viewModel.onEvent(BackupEvent.SectionToggled(section))
            advanceUntilIdle()
        }
        val beforeLastToggle = viewModel.uiState.value.step
        viewModel.onEvent(BackupEvent.SectionToggled(BackupSection.entries.first()))
        advanceUntilIdle()

        assertEquals(beforeLastToggle, viewModel.uiState.value.step)
        val summary = (viewModel.uiState.value.step as BackupStep.Confirm).summary
        assertTrue(summary.canRestore)
        assertEquals(listOf(BackupSection.entries.first()), summary.selectedSections)
    }

    @Test
    fun aFailedRestoreIsRefusedWithStorageUntouched() = runTest {
        applier.failure = IllegalStateException("store refused")
        importableViewModel()
        val viewModel = viewModel()

        viewModel.onEvent(BackupEvent.ImportSourceChosen(documentUri))
        advanceUntilIdle()
        viewModel.onEvent(BackupEvent.RestoreConfirmed)
        advanceUntilIdle()

        assertEquals(BackupStep.Refused(BackupRefusal.RESTORE_FAILED), viewModel.uiState.value.step)
    }

    @Test
    fun aNewerFormatVersionStillConfirmsWithItsWarning() = runTest {
        val newer = exportedBytes()
            .decodeToString()
            .replace("\"formatVersion\": 1", "\"formatVersion\": 3")
            .encodeToByteArray()
        documents.toRead = newer
        val viewModel = viewModel()

        viewModel.onEvent(BackupEvent.ImportSourceChosen(documentUri))
        advanceUntilIdle()

        val step = viewModel.uiState.value.step
        assertTrue(step is BackupStep.Confirm)
        assertTrue((step as BackupStep.Confirm).summary.warnings.contains(BackupNote.NewerVersion))
    }

    @Test
    fun resetAllSettingsClearsThroughTheRegistryAndOffersUndo() = runTest {
        val viewModel = viewModel()

        viewModel.onEvent(BackupEvent.ResetRequested)
        assertEquals(BackupStep.ConfirmReset, viewModel.uiState.value.step)

        viewModel.onEvent(BackupEvent.ResetConfirmed)
        advanceUntilIdle()

        assertEquals(1, settingsDefaultsReset.resetCount)
        assertEquals(BackupStep.Idle, viewModel.uiState.value.step)
        assertEquals(BackupNotice.SettingsReset, viewModel.uiState.value.notice)

        viewModel.onEvent(BackupEvent.UndoResetRequested)
        advanceUntilIdle()

        assertEquals(1, applier.applied.size)
        assertEquals(BackupStep.Idle, viewModel.uiState.value.step)
        assertNull(viewModel.uiState.value.notice)
    }

    @Test
    fun aFailedSnapshotKeepsSettingsAndTheImportCopyUntilResetIsRetried() = runTest {
        val original = exportedBytes()
        undoCopy = FakeUndoCopyStore(initial = original)
        exportRequests.failure = IllegalStateException("app index unavailable")
        val viewModel = viewModel()

        viewModel.onEvent(BackupEvent.ResetRequested)
        viewModel.onEvent(BackupEvent.ResetConfirmed)
        advanceUntilIdle()

        assertEquals(0, settingsDefaultsReset.resetCount)
        assertEquals(BackupStep.Idle, viewModel.uiState.value.step)
        assertEquals(BackupNotice.ResetFailed, viewModel.uiState.value.notice)
        assertTrue(viewModel.uiState.value.canUndoImport)
        assertTrue(original.contentEquals(undoCopy.read()))

        exportRequests.failure = null
        viewModel.onEvent(BackupEvent.ResetRequested)
        assertEquals(BackupStep.ConfirmReset, viewModel.uiState.value.step)
        viewModel.onEvent(BackupEvent.ResetConfirmed)
        advanceUntilIdle()

        assertEquals(1, settingsDefaultsReset.resetCount)
        assertEquals(BackupNotice.SettingsReset, viewModel.uiState.value.notice)
        assertNull(undoCopy.read())
    }

    @Test
    fun aFailedUndoSaysSoAndCanBeTriedAgain() = runTest {
        val viewModel = viewModel()
        viewModel.onEvent(BackupEvent.ResetRequested)
        viewModel.onEvent(BackupEvent.ResetConfirmed)
        advanceUntilIdle()
        applier.failure = IllegalStateException("store refused")

        viewModel.onEvent(BackupEvent.UndoResetRequested)
        advanceUntilIdle()

        assertEquals(BackupNotice.UndoFailed, viewModel.uiState.value.notice)
        applier.failure = null
        viewModel.onEvent(BackupEvent.UndoResetRequested)
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.notice)
    }

    @Test
    fun cancellingResetLeavesStoresAlone() = runTest {
        val viewModel = viewModel()

        viewModel.onEvent(BackupEvent.ResetRequested)
        viewModel.onEvent(BackupEvent.ResetCancelled)

        assertEquals(0, settingsDefaultsReset.resetCount)
        assertEquals(BackupStep.Idle, viewModel.uiState.value.step)
    }

    @Test
    fun aPasswordedExportWritesCiphertextOnlyThePasswordOpens() = runTest {
        val viewModel = viewModel()

        viewModel.suggestedFileName()
        viewModel.onEvent(BackupEvent.ExportTargetChosen(documentUri))
        viewModel.onEvent(BackupEvent.ExportPasswordConfirmed("correct horse".toCharArray()))
        advanceUntilIdle()

        val written = documents.written.getValue(documentUri)
        assertTrue(EncryptedBackupCodec.isEncrypted(written))
        val opened = EncryptedBackupCodec.decrypt(written, "correct horse".toCharArray())
        assertTrue(opened is DecryptedBackup)
        val read = BackupCodec.parse((opened as DecryptedBackup).bytes)
        assertEquals(BackupFixtures.NFC_TAG_ID, (read as BackupReady).document.layout.modes?.single()?.nfcTagId)
        assertEquals(
            BackupNotice.Exported("DastLauncher backup 2026-12-13.json"),
            viewModel.uiState.value.notice,
        )
    }

    @Test
    fun aPlainExportLeavesTheTagNumbersOut() = runTest {
        val viewModel = viewModel()

        viewModel.suggestedFileName()
        viewModel.onEvent(BackupEvent.ExportTargetChosen(documentUri))
        viewModel.onEvent(BackupEvent.ExportPasswordConfirmed(null))
        advanceUntilIdle()

        val written = documents.written.getValue(documentUri).decodeToString()
        assertTrue(written.contains("\"Car\""))
        assertFalse(written.contains(BackupFixtures.NFC_TAG_ID))
    }

    @Test
    fun aCancelledPasswordStepWritesNothingAndLeavesNoEmptyFile() = runTest {
        val viewModel = viewModel()

        viewModel.suggestedFileName()
        viewModel.onEvent(BackupEvent.ExportTargetChosen(documentUri))
        viewModel.onEvent(BackupEvent.ExportPasswordCancelled)
        advanceUntilIdle()

        assertTrue(documents.written.isEmpty())
        assertEquals(listOf(documentUri), documents.discarded)
        assertEquals(BackupStep.Idle, viewModel.uiState.value.step)
    }

    @Test
    fun withoutAnImportThereIsNothingToUndo() = runTest {
        val viewModel = viewModel()
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.canUndoImport)
    }

    @Test
    fun undoingTheLastImportShowsWhatChangesAndWritesOnlyAfterReplace() = runTest {
        undoCopy = FakeUndoCopyStore(initial = exportedBytes())
        val viewModel = viewModel()
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.canUndoImport)

        viewModel.onEvent(BackupEvent.UndoImportRequested)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.step is BackupStep.Confirm)
        assertTrue(applier.applied.isEmpty())

        viewModel.onEvent(BackupEvent.RestoreConfirmed)
        advanceUntilIdle()
        assertEquals(1, applier.applied.size)
        assertTrue(viewModel.uiState.value.step is BackupStep.Done)
    }

    @Test
    fun aResetTakesTheUndoOfTheLastImportAway() = runTest {
        undoCopy = FakeUndoCopyStore(initial = exportedBytes())
        val viewModel = viewModel()
        advanceUntilIdle()

        viewModel.onEvent(BackupEvent.ResetRequested)
        viewModel.onEvent(BackupEvent.ResetConfirmed)
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.canUndoImport)
        assertNull(undoCopy.savedBytes)

        applier.onApply = { undoCopy.save(exportedBytes()) }
        viewModel.onEvent(BackupEvent.UndoResetRequested)
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.canUndoImport)
    }

    @Test
    fun aPickerThatWorksAgainClearsTheMessageThatItIsMissing() = runTest {
        val viewModel = viewModel()
        viewModel.onEvent(BackupEvent.PickerMissing)
        assertEquals(BackupNotice.PickerMissing, viewModel.uiState.value.notice)

        viewModel.onEvent(BackupEvent.ExportTargetChosen(documentUri))

        assertNull(viewModel.uiState.value.notice)
    }

    @Test
    fun anEncryptedImportAsksForItsPasswordBeforeParsing() = runTest {
        documents.toRead = EncryptedBackupCodec.encrypt(exportedBytes(), "pw".toCharArray())
        val viewModel = viewModel()

        viewModel.onEvent(BackupEvent.ImportSourceChosen(documentUri))
        advanceUntilIdle()

        assertEquals(BackupStep.ImportPassword(failed = false), viewModel.uiState.value.step)
        assertTrue(applier.applied.isEmpty())
    }

    @Test
    fun aWrongPasswordKeepsTheDialogAndTheRightOneConfirms() = runTest {
        documents.toRead = EncryptedBackupCodec.encrypt(exportedBytes(), "pw".toCharArray())
        val viewModel = viewModel()

        viewModel.onEvent(BackupEvent.ImportSourceChosen(documentUri))
        advanceUntilIdle()
        viewModel.onEvent(BackupEvent.ImportPasswordConfirmed("wrong".toCharArray()))
        advanceUntilIdle()

        assertEquals(BackupStep.ImportPassword(failed = true), viewModel.uiState.value.step)
        assertTrue(applier.applied.isEmpty())

        viewModel.onEvent(BackupEvent.ImportPasswordConfirmed("pw".toCharArray()))
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.step is BackupStep.Confirm)
        assertTrue(applier.applied.isEmpty())
    }

    @Test
    fun anUnsupportedEncryptionVersionIsRefused() = runTest {
        val encrypted = EncryptedBackupCodec.encrypt(exportedBytes(), "pw".toCharArray()).copyOf()
        encrypted[8] = 2
        documents.toRead = encrypted
        val viewModel = viewModel()

        viewModel.onEvent(BackupEvent.ImportSourceChosen(documentUri))
        advanceUntilIdle()
        viewModel.onEvent(BackupEvent.ImportPasswordConfirmed("pw".toCharArray()))
        advanceUntilIdle()

        assertEquals(BackupStep.Refused(BackupRefusal.ENCRYPTION_UNSUPPORTED), viewModel.uiState.value.step)
        assertTrue(applier.applied.isEmpty())
    }

    @Test
    fun unlockingAnEncryptedFileLeavesTheMainThreadFree() = runTest {
        documents.toRead = EncryptedBackupCodec.encrypt(exportedBytes(), "pw".toCharArray())
        val busy = StandardTestDispatcher(mainDispatcherRule.testDispatcher.scheduler)
        worker = busy
        val viewModel = viewModel()
        viewModel.onEvent(BackupEvent.ImportSourceChosen(documentUri))

        viewModel.onEvent(BackupEvent.ImportPasswordConfirmed("pw".toCharArray()))

        assertEquals(BackupStep.Reading, viewModel.uiState.value.step)
        busy.scheduler.advanceUntilIdle()
        assertTrue(viewModel.uiState.value.step is BackupStep.Confirm)
    }

    @Test
    fun aConfirmedExportIsWrittenEvenAfterLeavingThePage() = runTest {
        val busy = StandardTestDispatcher(mainDispatcherRule.testDispatcher.scheduler)
        worker = busy
        val viewModel = viewModel()
        viewModel.onEvent(BackupEvent.ExportTargetChosen(documentUri))
        viewModel.onEvent(BackupEvent.ExportPasswordConfirmed("pw".toCharArray()))

        assertEquals(BackupStep.Exporting, viewModel.uiState.value.step)
        viewModel.viewModelScope.cancel()
        busy.scheduler.advanceUntilIdle()

        val opened = EncryptedBackupCodec.decrypt(documents.written.getValue(documentUri), "pw".toCharArray())
        assertTrue(opened is DecryptedBackup)
    }

    @Test
    fun aCancelledPasswordImportDropsTheFile() = runTest {
        documents.toRead = EncryptedBackupCodec.encrypt(exportedBytes(), "pw".toCharArray())
        val viewModel = viewModel()

        viewModel.onEvent(BackupEvent.ImportSourceChosen(documentUri))
        advanceUntilIdle()
        viewModel.onEvent(BackupEvent.ImportPasswordCancelled)

        assertEquals(BackupStep.Idle, viewModel.uiState.value.step)
        assertTrue(applier.applied.isEmpty())
    }
}

private class FakeSettingsDefaultsReset : SettingsDefaultsReset {
    var resetCount: Int = 0
        private set

    override suspend fun reset() {
        resetCount++
    }
}
