package dev.sebesta.dastlauncher.feature.settings.backup

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.core.datastore.SettingsDefaultsReset
import dev.sebesta.dastlauncher.data.backup.BackupCodec
import dev.sebesta.dastlauncher.data.backup.BackupReady
import dev.sebesta.dastlauncher.data.backup.BackupRefused
import dev.sebesta.dastlauncher.data.backup.BackupSection
import dev.sebesta.dastlauncher.data.backup.DecryptedBackup
import dev.sebesta.dastlauncher.data.backup.EncryptedBackupCodec
import dev.sebesta.dastlauncher.data.backup.EncryptedBackupRefusal
import dev.sebesta.dastlauncher.data.backup.EncryptedBackupRefused
import dev.sebesta.dastlauncher.data.backup.ImportPlan
import dev.sebesta.dastlauncher.data.backup.ImportRefused
import dev.sebesta.dastlauncher.data.backup.ImportSummary
import dev.sebesta.dastlauncher.data.backup.UnencryptedBackup
import dev.sebesta.dastlauncher.feature.settings.R
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

/**
 * The backup page's state machine: write one file, read one file, ask before replacing, replace only when asked
 * (settings spec rules 43 and 51-59), and reset section-4 defaults through [SettingsDefaultsReset] (rule 41).
 *
 * Nothing is written to storage until "Replace" on the confirmation, and nothing is applied when the user cancels a
 * picker, clears every section or closes a dialog. The pickers themselves are the host's: this holds the answers.
 *
 * @param today the date an export writes and names its file after, injectable so a test names one day (rule 43);
 * the production constructor leaves it at the device date.
 */
@HiltViewModel
@Suppress("TooManyFunctions")
internal class BackupViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val exportRequests: ExportRequestSource,
    private val importRequests: ImportRequestSource,
    private val applier: BackupApplier,
    private val documents: BackupDocuments,
    private val installOrigin: InstallOriginSource,
    private val settingsDefaultsReset: SettingsDefaultsReset,
) : ViewModel() {
    internal constructor(
        context: Context,
        exportRequests: ExportRequestSource,
        importRequests: ImportRequestSource,
        applier: BackupApplier,
        documents: BackupDocuments,
        installOrigin: InstallOriginSource,
        settingsDefaultsReset: SettingsDefaultsReset,
        today: () -> LocalDate,
    ) : this(context, exportRequests, importRequests, applier, documents, installOrigin, settingsDefaultsReset) {
        this.today = today
    }

    private var today: () -> LocalDate = { LocalDate.now() }
    private val machine = MutableStateFlow(BackupUiState())

    val uiState: StateFlow<BackupUiState> = machine.asStateFlow()

    private var exportDate: LocalDate? = null
    private var ready: BackupReady? = null
    private var plan: ImportPlan? = null
    private var selected: Set<BackupSection> = BackupSection.entries.toSet()
    private var resetUndoBytes: ByteArray? = null
    private var pendingExportUri: Uri? = null
    private var pendingImportBytes: ByteArray? = null

    /** The name the save picker offers; the file the export then writes carries the same date (rule 43). */
    fun suggestedFileName(): String {
        val writtenOn = today()
        exportDate = writtenOn
        return "${context.getString(R.string.backup_file_name, writtenOn)}$FILE_EXTENSION"
    }

    fun onEvent(event: BackupEvent) {
        when (event) {
            is BackupEvent.ExportPasswordConfirmed,
            BackupEvent.ExportPasswordCancelled,
            is BackupEvent.ImportPasswordConfirmed,
            BackupEvent.ImportPasswordCancelled,
            -> onPasswordEvent(event)

            BackupEvent.ResetRequested,
            BackupEvent.ResetCancelled,
            BackupEvent.ResetConfirmed,
            BackupEvent.UndoResetRequested,
            -> onResetEvent(event)

            else -> onFileEvent(event)
        }
    }

    private fun onPasswordEvent(event: BackupEvent) {
        when (event) {
            is BackupEvent.ExportPasswordConfirmed -> {
                val uri = pendingExportUri
                pendingExportUri = null
                if (uri != null) export(uri, event.password)
            }

            BackupEvent.ExportPasswordCancelled -> {
                pendingExportUri = null
                machine.update { it.copy(step = BackupStep.Idle) }
            }

            is BackupEvent.ImportPasswordConfirmed -> unlock(event.password)

            BackupEvent.ImportPasswordCancelled -> forget()

            else -> Unit
        }
    }

    private fun onFileEvent(event: BackupEvent) {
        when (event) {
            // The host opens a system picker; the page changes nothing until it answers.
            BackupEvent.ExportRequested, BackupEvent.ImportRequested -> Unit

            // The host opens the picker again, and the refusal it replaces is gone with it (rules 52 and 53).
            BackupEvent.ChooseAnotherFileRequested -> machine.update { it.copy(step = BackupStep.Idle) }

            // A cancelled picker writes nothing and says nothing (rule 43, section 3).
            BackupEvent.ExportCancelled -> {
                pendingExportUri = null
                machine.update { it.copy(step = BackupStep.Idle) }
            }

            BackupEvent.ImportCancelled -> forget()

            is BackupEvent.ExportTargetChosen -> {
                pendingExportUri = event.uri
                machine.update { it.copy(step = BackupStep.ExportPassword) }
            }

            is BackupEvent.ImportSourceChosen -> read(event.uri)

            is BackupEvent.SectionToggled -> toggle(event.section)

            BackupEvent.RestoreConfirmed -> restore()

            BackupEvent.RestoreCancelled, BackupEvent.Dismissed -> forget()

            BackupEvent.NoticeShown -> machine.update { it.copy(notice = null) }

            BackupEvent.PickerMissing -> machine.update {
                it.copy(step = BackupStep.Idle, notice = BackupNotice.PickerMissing)
            }

            else -> Unit
        }
    }

    private fun onResetEvent(event: BackupEvent) {
        when (event) {
            BackupEvent.ResetRequested -> {
                if (machine.value.step == BackupStep.Idle) {
                    machine.update { it.copy(step = BackupStep.ConfirmReset, notice = null) }
                }
            }

            BackupEvent.ResetCancelled -> machine.update { it.copy(step = BackupStep.Idle) }

            BackupEvent.ResetConfirmed -> resetSettings()

            BackupEvent.UndoResetRequested -> undoReset()

            else -> Unit
        }
    }

    private fun export(uri: Uri, password: CharArray?) {
        viewModelScope.launch {
            machine.update { it.copy(step = BackupStep.Exporting, notice = null) }
            val writtenOn = exportDate ?: today()
            try {
                val written = guarded {
                    val plaintext = BackupCodec
                        .serialise(BackupCodec.export(exportRequests.exportRequest(writtenOn)))
                        .encodeToByteArray()
                    // An unencrypted export *is* the plaintext buffer, so only the buffer we
                    // encrypted is ours to erase: zeroing a plain export would write a file of
                    // zeros, because the writer may still hold that array.
                    val secret = password?.takeIf { it.isNotEmpty() }
                    try {
                        // Never write a file the importer would refuse for its size.
                        require(plaintext.size <= BackupCodec.MAX_DOCUMENT_BYTES) {
                            "Backup document is over the import size ceiling"
                        }
                        val bytes = if (secret == null) {
                            plaintext
                        } else {
                            EncryptedBackupCodec.encrypt(plaintext, secret)
                        }
                        documents.write(uri, bytes)
                    } finally {
                        if (secret != null) plaintext.fill(0)
                    }
                }
                val notice = if (written.isSuccess) {
                    // A provider's own path segment is an opaque document id, so the notice names the offered file.
                    BackupNotice.Exported("${context.getString(R.string.backup_file_name, writtenOn)}$FILE_EXTENSION")
                } else {
                    BackupNotice.ExportFailed
                }
                machine.update { it.copy(step = BackupStep.Idle, notice = notice) }
            } finally {
                password?.fill(NULL_CHAR)
            }
        }
    }

    private fun read(uri: Uri) {
        viewModelScope.launch {
            machine.update { it.copy(step = BackupStep.Reading, notice = null) }
            machine.update { it.copy(step = stepFor(uri)) }
        }
    }

    private suspend fun stepFor(uri: Uri): BackupStep {
        // The install-ID check of rules 66-68 runs before any store opens; the file waits until it is this install's.
        val origin = guarded { installOrigin.origin() }
            .getOrElse { return BackupStep.Refused(BackupRefusal.READ_FAILED) }
        if (origin.discardsStoredData) return BackupStep.Refused(BackupRefusal.OTHER_INSTALL)
        val bytes = guarded { documents.read(uri) }
            .getOrElse { return BackupStep.Refused(BackupRefusal.READ_FAILED) }
        if (EncryptedBackupCodec.isEncrypted(bytes)) {
            pendingImportBytes = bytes
            return BackupStep.ImportPassword(failed = false)
        }
        return parseStep(bytes)
    }

    /**
     * The password dialog's answer for the file [stepFor] parked: the codec opens it or refuses, a wrong password
     * keeps the dialog with its error, and the plaintext then takes the same path a plain file does. The password
     * array is wiped whether the decrypt worked or not.
     */
    private fun unlock(password: CharArray) {
        val bytes = pendingImportBytes
        if (bytes == null) {
            password.fill(NULL_CHAR)
            return
        }
        viewModelScope.launch {
            machine.update { it.copy(step = BackupStep.Reading, notice = null) }
            val read = try {
                guarded { EncryptedBackupCodec.decrypt(bytes, password) }
            } finally {
                password.fill(NULL_CHAR)
            }
            when (val opened = read.getOrNull()) {
                is DecryptedBackup -> {
                    val step = parseStep(opened.bytes)
                    opened.bytes.fill(0)
                    bytes.fill(0)
                    pendingImportBytes = null
                    machine.update { it.copy(step = step) }
                }

                is UnencryptedBackup -> machine.update { it.copy(step = parseStep(opened.bytes)) }

                is EncryptedBackupRefused -> machine.update {
                    it.copy(step = encryptedRefusalStep(opened))
                }

                else -> machine.update { it.copy(step = BackupStep.Refused(BackupRefusal.READ_FAILED)) }
            }
        }
    }

    private fun encryptedRefusalStep(refused: EncryptedBackupRefused): BackupStep = when (refused.reason) {
        EncryptedBackupRefusal.DECRYPTION_FAILED -> BackupStep.ImportPassword(failed = true)
        EncryptedBackupRefusal.UNSUPPORTED_VERSION -> BackupStep.Refused(BackupRefusal.ENCRYPTION_UNSUPPORTED)
        EncryptedBackupRefusal.MALFORMED -> BackupStep.Refused(BackupRefusal.INVALID_FILE)
    }

    private suspend fun parseStep(bytes: ByteArray): BackupStep = when (val read = BackupCodec.parse(bytes)) {
        is BackupRefused -> BackupStep.Refused(BackupRefusal.of(read.reason))
        is BackupReady -> plan(read, selected)
    }

    private suspend fun plan(ready: BackupReady, sections: Set<BackupSection>): BackupStep {
        val outcome = guarded { BackupCodec.planImport(importRequests.importRequest(ready, sections)) }
            .getOrElse { return BackupStep.Refused(BackupRefusal.READ_FAILED) }
        return when (outcome) {
            is ImportRefused -> BackupStep.Refused(BackupRefusal.of(outcome.reason))
            is ImportSummary -> confirm(ready, outcome.plan, sections)
        }
    }

    private fun confirm(ready: BackupReady, plan: ImportPlan, sections: Set<BackupSection>): BackupStep {
        this.ready = ready
        this.plan = plan
        selected = sections
        return BackupStep.Confirm(restoreSummary(ready.document, plan, sections))
    }

    private fun toggle(section: BackupSection) {
        if (machine.value.step !is BackupStep.Confirm) return
        val ready = ready ?: return
        val updated = if (section in selected) selected - section else selected + section
        // A restore with nothing ticked writes nothing, so the last box does not clear (rule 56).
        if (updated.isEmpty()) return
        viewModelScope.launch {
            machine.update { it.copy(step = BackupStep.Reading) }
            machine.update { it.copy(step = plan(ready, updated)) }
        }
    }

    private fun restore() {
        // A second Replace tap while the first restore runs must not start another one.
        if (machine.value.step !is BackupStep.Confirm) return
        val plan = plan ?: return
        viewModelScope.launch {
            machine.update { it.copy(step = BackupStep.Applying) }
            val outcome = guarded { applier.apply(plan) }
            val step = if (outcome.isSuccess) {
                BackupStep.Done(restoreReport(plan))
            } else {
                BackupStep.Refused(BackupRefusal.RESTORE_FAILED)
            }
            machine.update { it.copy(step = step) }
        }
    }

    private fun resetSettings() {
        viewModelScope.launch {
            machine.update { it.copy(step = BackupStep.Applying, notice = null) }
            val snapshot = guarded {
                BackupCodec.serialise(BackupCodec.export(exportRequests.exportRequest(today()))).encodeToByteArray()
            }
            resetUndoBytes = snapshot.getOrNull()
            val cleared = guarded { settingsDefaultsReset.reset() }
            machine.update {
                it.copy(
                    step = BackupStep.Idle,
                    notice = if (cleared.isSuccess) BackupNotice.SettingsReset else null,
                )
            }
            if (cleared.isFailure) resetUndoBytes = null
        }
    }

    private fun undoReset() {
        val bytes = resetUndoBytes ?: return
        viewModelScope.launch {
            machine.update { it.copy(step = BackupStep.Applying, notice = null) }
            guarded {
                when (val read = BackupCodec.parse(bytes)) {
                    is BackupRefused -> error("undo snapshot unreadable")

                    is BackupReady -> when (
                        val outcome = BackupCodec.planImport(
                            importRequests.importRequest(read, setOf(BackupSection.SETTINGS)),
                        )
                    ) {
                        is ImportRefused -> error("undo plan refused")
                        is ImportSummary -> applier.apply(outcome.plan)
                    }
                }
            }
            resetUndoBytes = null
            machine.update { it.copy(step = BackupStep.Idle, notice = null) }
        }
    }

    /** Back to the two rows, with nothing remembered: the next import reads and plans from its own file. */
    private fun forget() {
        ready = null
        plan = null
        selected = BackupSection.entries.toSet()
        pendingExportUri = null
        pendingImportBytes?.fill(0)
        pendingImportBytes = null
        machine.update { it.copy(step = BackupStep.Idle) }
    }

    /** Runs [block], turning a provider's or a store's failure into what the page reports; a cancel still cancels. */
    @Suppress("TooGenericExceptionCaught")
    private suspend fun <T> guarded(block: suspend () -> T): Result<T> =
        try {
            Result.success(block())
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            Result.failure(failure)
        }
}

private const val FILE_EXTENSION: String = ".json"
private const val NULL_CHAR: Char = Char.MIN_VALUE
