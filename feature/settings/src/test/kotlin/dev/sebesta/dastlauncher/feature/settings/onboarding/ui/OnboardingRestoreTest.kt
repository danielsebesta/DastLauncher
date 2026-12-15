package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.datastore.SettingsDefaultsReset
import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import dev.sebesta.dastlauncher.data.backup.BackupCodec
import dev.sebesta.dastlauncher.data.backup.BackupSection
import dev.sebesta.dastlauncher.data.backup.EncryptedBackupCodec
import dev.sebesta.dastlauncher.data.backup.InstallOrigin
import dev.sebesta.dastlauncher.feature.settings.backup.BackupEvent
import dev.sebesta.dastlauncher.feature.settings.backup.BackupRefusal
import dev.sebesta.dastlauncher.feature.settings.backup.BackupStep
import dev.sebesta.dastlauncher.feature.settings.backup.BackupViewModel
import dev.sebesta.dastlauncher.feature.settings.backup.fakes.BackupFixtures
import dev.sebesta.dastlauncher.feature.settings.backup.fakes.FakeBackupApplier
import dev.sebesta.dastlauncher.feature.settings.backup.fakes.FakeBackupDocuments
import dev.sebesta.dastlauncher.feature.settings.backup.fakes.FakeExportRequests
import dev.sebesta.dastlauncher.feature.settings.backup.fakes.FakeImportRequests
import dev.sebesta.dastlauncher.feature.settings.backup.fakes.FakeInstallOrigin
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * The welcome screen's restore without a system picker: the fakes answer the document provider, the stores and the
 * install-ID check, and the test watches which events the first run is told about.
 *
 * The import itself is [BackupViewModel]'s, so these tests only cover what the first run does with each ending.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class OnboardingRestoreTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val documents = FakeBackupDocuments()
    private val applier = FakeBackupApplier()
    private val installOrigin = FakeInstallOrigin()
    private val importRequests = FakeImportRequests()

    private val events = mutableListOf<OnboardingEvent>()

    private val documentUri: Uri = Uri.parse("content://documents/primary:Download/backup.json")

    private lateinit var backup: BackupViewModel

    private fun restore(): OnboardingRestore {
        backup = BackupViewModel(
            context = ApplicationProvider.getApplicationContext(),
            exportRequests = FakeExportRequests(),
            importRequests = importRequests,
            applier = applier,
            documents = documents,
            installOrigin = installOrigin,
            settingsDefaultsReset = NoopSettingsDefaultsReset(),
        )
        return OnboardingRestore(
            send = { event -> backup.onEvent(event) },
            onEvent = { event -> events += event },
        )
    }

    /** The step the route's effect reads off the state machine before it hands it to the first run. */
    private fun step(): BackupStep = backup.uiState.value.step

    /** The bytes a working export writes, the same document a working import reads back. */
    private fun exportedBytes(): ByteArray =
        BackupCodec.serialise(BackupCodec.export(BackupFixtures.exportRequest(BackupFixtures.writtenOn)))
            .encodeToByteArray()

    @Test
    fun aWrittenFileEndsTheFirstRun() = runTest {
        documents.toRead = exportedBytes()
        val restore = restore()

        restore.requested()
        assertEquals(listOf<OnboardingEvent>(OnboardingEvent.RestoreRequested), events)

        restore.answered(BackupEvent.ImportSourceChosen(documentUri))
        advanceUntilIdle()
        restore.answered(BackupEvent.RestoreConfirmed)
        advanceUntilIdle()

        assertEquals(1, applier.applied.size)
        assertEquals(BackupSection.entries.toSet(), importRequests.selected)
        val done = step()
        assertTrue(done is BackupStep.Done)
        restore.reached(done)

        assertEquals(
            listOf(OnboardingEvent.RestoreRequested, OnboardingEvent.RestoreFinished),
            events,
        )
        // The report is the backup page's, so the state machine is left at rest for a later visit.
        assertEquals(BackupStep.Idle, step())
    }

    @Test
    fun aCancelledPickerLeavesTheWelcomeScreenWithItsLine() = runTest {
        val restore = restore()

        restore.requested()
        restore.answered(BackupEvent.ImportCancelled)

        assertEquals(
            listOf(OnboardingEvent.RestoreRequested, OnboardingEvent.RestoreStopped),
            events,
        )
        assertTrue(applier.applied.isEmpty())
        assertEquals(0, documents.reads)
    }

    @Test
    fun aCancelledConfirmationWritesNothingAndSaysSo() = runTest {
        documents.toRead = exportedBytes()
        val restore = restore()

        restore.requested()
        restore.answered(BackupEvent.ImportSourceChosen(documentUri))
        advanceUntilIdle()
        restore.answered(BackupEvent.RestoreCancelled)

        assertTrue(applier.applied.isEmpty())
        assertEquals(
            listOf(OnboardingEvent.RestoreRequested, OnboardingEvent.RestoreStopped),
            events,
        )
    }

    @Test
    fun aWrongPasswordKeepsTheDialogAndTellsTheFirstRunNothing() = runTest {
        documents.toRead = EncryptedBackupCodec.encrypt(exportedBytes(), "pw".toCharArray())
        val restore = restore()

        restore.requested()
        restore.answered(BackupEvent.ImportSourceChosen(documentUri))
        advanceUntilIdle()
        restore.answered(BackupEvent.ImportPasswordConfirmed("wrong".toCharArray()))
        advanceUntilIdle()

        assertEquals(listOf<OnboardingEvent>(OnboardingEvent.RestoreRequested), events)
        assertEquals(BackupStep.ImportPassword(failed = true), step())
        assertTrue(applier.applied.isEmpty())
    }

    @Test
    fun aCorruptFileIsRefusedAndClosingItSaysNothingWasRestored() = runTest {
        documents.toRead = "{ not a backup".encodeToByteArray()
        val restore = restore()

        restore.requested()
        restore.answered(BackupEvent.ImportSourceChosen(documentUri))
        advanceUntilIdle()

        assertEquals(listOf<OnboardingEvent>(OnboardingEvent.RestoreRequested), events)
        assertEquals(BackupStep.Refused(BackupRefusal.INVALID_FILE), step())

        restore.answered(BackupEvent.Dismissed)

        assertEquals(
            listOf(OnboardingEvent.RestoreRequested, OnboardingEvent.RestoreStopped),
            events,
        )
        assertTrue(applier.applied.isEmpty())
    }

    @Test
    fun anotherInstallsFileIsRefusedBeforeItIsReadAndNeverEndsTheFirstRun() = runTest {
        installOrigin.current = InstallOrigin.TRANSFERRED
        documents.toRead = exportedBytes()
        val restore = restore()

        restore.requested()
        restore.answered(BackupEvent.ImportSourceChosen(documentUri))
        advanceUntilIdle()

        assertEquals(0, documents.reads)
        val refused = step()
        assertEquals(BackupStep.Refused(BackupRefusal.OTHER_INSTALL), refused)
        restore.reached(refused)

        assertEquals(listOf<OnboardingEvent>(OnboardingEvent.RestoreRequested), events)
        assertTrue(applier.applied.isEmpty())
    }

    @Test
    fun aFailedWriteStaysOnTheWelcomeScreen() = runTest {
        applier.failure = IllegalStateException("store refused")
        documents.toRead = exportedBytes()
        val restore = restore()

        restore.requested()
        restore.answered(BackupEvent.ImportSourceChosen(documentUri))
        advanceUntilIdle()
        restore.answered(BackupEvent.RestoreConfirmed)
        advanceUntilIdle()

        val refused = step()
        assertEquals(BackupStep.Refused(BackupRefusal.RESTORE_FAILED), refused)
        restore.reached(refused)
        restore.answered(BackupEvent.Dismissed)

        assertEquals(
            listOf(OnboardingEvent.RestoreRequested, OnboardingEvent.RestoreStopped),
            events,
        )
    }
}

private class NoopSettingsDefaultsReset : SettingsDefaultsReset {
    override suspend fun reset() = Unit
}
