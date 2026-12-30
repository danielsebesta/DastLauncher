package dev.sebesta.dastlauncher.feature.settings.backup

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.core.common.DefaultDispatcher
import dev.sebesta.dastlauncher.core.datastore.SettingsDefaultsReset
import dev.sebesta.dastlauncher.data.backup.BackupCodec
import dev.sebesta.dastlauncher.data.backup.BackupReady
import dev.sebesta.dastlauncher.data.backup.BackupRefused
import dev.sebesta.dastlauncher.data.backup.BackupSection
import dev.sebesta.dastlauncher.data.backup.DecryptedBackup
import dev.sebesta.dastlauncher.data.backup.EncryptedBackupCodec
import dev.sebesta.dastlauncher.data.backup.EncryptedBackupRefusal
import dev.sebesta.dastlauncher.data.backup.EncryptedBackupRefused
import dev.sebesta.dastlauncher.data.backup.ExportRequest
import dev.sebesta.dastlauncher.data.backup.ImportOutcome
import dev.sebesta.dastlauncher.data.backup.ImportPlan
import dev.sebesta.dastlauncher.data.backup.ImportRefused
import dev.sebesta.dastlauncher.data.backup.ImportSummary
import dev.sebesta.dastlauncher.data.backup.UnencryptedBackup
import dev.sebesta.dastlauncher.feature.settings.R
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import javax.inject.Inject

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
    private val undoCopy: BackupUndoCopyStore,
    @DefaultDispatcher private val worker: CoroutineDispatcher,
) : ViewModel() {
    internal constructor(
        context: Context,
        exportRequests: ExportRequestSource,
        importRequests: ImportRequestSource,
        applier: BackupApplier,
        documents: BackupDocuments,
        installOrigin: InstallOriginSource,
        settingsDefaultsReset: SettingsDefaultsReset,
        undoCopy: BackupUndoCopyStore,
        worker: CoroutineDispatcher,
        today: () -> LocalDate,
    ) : this(
        context,
        exportRequests,
        importRequests,
        applier,
        documents,
        installOrigin,
        settingsDefaultsReset,
        undoCopy,
        worker,
    ) {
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
    private var planning: Job? = null

    init {
        viewModelScope.launch { refreshUndoImport() }
    }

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

            BackupEvent.UndoImportRequested -> undoImport()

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
                pendingExportUri?.let(::discard)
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
            BackupEvent.ExportRequested, BackupEvent.ImportRequested -> Unit

            BackupEvent.ChooseAnotherFileRequested -> machine.update { it.copy(step = BackupStep.Idle) }

            BackupEvent.ExportCancelled -> {
                pendingExportUri = null
                machine.update { it.copy(step = BackupStep.Idle) }
            }

            BackupEvent.ImportCancelled -> forget()

            is BackupEvent.ExportTargetChosen -> {
                pendingExportUri = event.uri
                machine.update { it.copy(step = BackupStep.ExportPassword, notice = null) }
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
                val written = withContext(NonCancellable) {
                    guarded { documents.write(uri, exportedBytes(writtenOn, password)) }
                }
                if (written.isFailure) discard(uri)
                val notice = if (written.isSuccess) {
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

    private suspend fun exportedBytes(writtenOn: LocalDate, password: CharArray?): ByteArray {
        val secret = password?.takeIf { it.isNotEmpty() }
        val request = exportRequests.exportRequest(writtenOn).copy(includeNfcTags = secret != null)
        val plaintext = plainBytes(request)
        if (secret == null) return plaintext
        return try {
            withContext(worker) { EncryptedBackupCodec.encrypt(plaintext, secret) }
        } finally {
            plaintext.fill(0)
        }
    }

    private suspend fun plainBytes(request: ExportRequest): ByteArray = withContext(worker) {
        BackupCodec.serialise(BackupCodec.export(request)).encodeToByteArray().also {
            require(it.size <= BackupCodec.MAX_DOCUMENT_BYTES) { "Backup document is over the import size ceiling" }
        }
    }

    private fun discard(uri: Uri) {
        viewModelScope.launch { guarded { documents.discardIfEmpty(uri) } }
    }

    private fun read(uri: Uri) {
        viewModelScope.launch {
            machine.update { it.copy(step = BackupStep.Reading, notice = null) }
            machine.update { it.copy(step = stepFor(uri)) }
        }
    }

    private suspend fun stepFor(uri: Uri): BackupStep {
        val origin = guarded { installOrigin.origin() }
            .getOrElse { return BackupStep.Refused(BackupRefusal.READ_FAILED) }
        if (origin.discardsStoredData) return BackupStep.Refused(BackupRefusal.OTHER_INSTALL)
        val bytes = guarded { documents.read(uri) }
            .getOrElse { return BackupStep.Refused(BackupRefusal.READ_FAILED) }
        if (OtherLauncherBackup.isOne(bytes)) return BackupStep.Refused(BackupRefusal.OTHER_LAUNCHER)
        if (EncryptedBackupCodec.isEncrypted(bytes)) {
            pendingImportBytes = bytes
            return BackupStep.ImportPassword(failed = false)
        }
        return parseStep(bytes)
    }

    private fun unlock(password: CharArray) {
        val bytes = pendingImportBytes
        if (bytes == null) {
            password.fill(NULL_CHAR)
            return
        }
        viewModelScope.launch {
            machine.update { it.copy(step = BackupStep.Reading, notice = null) }
            val read = try {
                guarded { withContext(worker) { EncryptedBackupCodec.decrypt(bytes, password) } }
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

    private suspend fun parseStep(bytes: ByteArray): BackupStep =
        when (val read = withContext(worker) { BackupCodec.parse(bytes) }) {
            is BackupRefused -> BackupStep.Refused(BackupRefusal.of(read.reason))
            is BackupReady -> plan(read, selected)
        }

    private suspend fun plan(ready: BackupReady, sections: Set<BackupSection>): BackupStep {
        val outcome = guarded { planned(ready, sections) }
            .getOrElse { return BackupStep.Refused(BackupRefusal.READ_FAILED) }
        return when (outcome) {
            is ImportRefused -> BackupStep.Refused(BackupRefusal.of(outcome.reason))
            is ImportSummary -> confirm(ready, outcome.plan, sections)
        }
    }

    private suspend fun planned(ready: BackupReady, sections: Set<BackupSection>): ImportOutcome {
        val request = importRequests.importRequest(ready, sections)
        return withContext(worker) { BackupCodec.planImport(request) }
    }

    private fun confirm(ready: BackupReady, plan: ImportPlan, sections: Set<BackupSection>): BackupStep {
        this.ready = ready
        this.plan = plan
        selected = sections
        return BackupStep.Confirm(restoreSummary(ready.document, plan, sections))
    }

    private fun toggle(section: BackupSection) {
        val shown = machine.value.step as? BackupStep.Confirm ?: return
        val ready = ready ?: return
        val updated = if (section in selected) selected - section else selected + section
        if (updated.isEmpty()) return
        selected = updated
        machine.update { it.copy(step = BackupStep.Confirm(shown.summary.withSelection(updated))) }
        planning?.cancel()
        planning = viewModelScope.launch {
            val next = plan(ready, updated)
            machine.update { it.copy(step = next) }
        }
    }

    private fun restore() {
        if (machine.value.step !is BackupStep.Confirm) return
        viewModelScope.launch {
            planning?.join()
            if (machine.value.step !is BackupStep.Confirm) return@launch
            val plan = plan ?: return@launch
            machine.update { it.copy(step = BackupStep.Applying) }
            val outcome = guarded { applier.apply(plan) }
            val step = if (outcome.isSuccess) {
                BackupStep.Done(restoreReport(plan))
            } else {
                BackupStep.Refused(BackupRefusal.RESTORE_FAILED)
            }
            machine.update { it.copy(step = step) }
            refreshUndoImport()
        }
    }

    private fun undoImport() {
        viewModelScope.launch {
            machine.update { it.copy(step = BackupStep.Reading, notice = null) }
            val copy = guarded { undoCopy.read() }.getOrNull()
            selected = BackupSection.entries.toSet()
            val step = if (copy == null) BackupStep.Refused(BackupRefusal.READ_FAILED) else parseStep(copy)
            machine.update { it.copy(step = step) }
        }
    }

    private suspend fun refreshUndoImport() {
        val available = guarded { undoCopy.read() }.getOrNull() != null
        machine.update { it.copy(canUndoImport = available) }
    }

    private fun resetSettings() {
        if (machine.value.step != BackupStep.ConfirmReset) return
        viewModelScope.launch {
            machine.update { it.copy(step = BackupStep.Applying, notice = null) }
            val reset = guarded {
                val snapshot = plainBytes(exportRequests.exportRequest(today()))
                settingsDefaultsReset.reset()
                snapshot
            }
            resetUndoBytes = reset.getOrNull()
            if (reset.isSuccess) {
                guarded { undoCopy.clear() }
                refreshUndoImport()
            }
            val notice = if (reset.isSuccess) BackupNotice.SettingsReset else BackupNotice.ResetFailed
            machine.update { it.copy(step = BackupStep.Idle, notice = notice) }
        }
    }

    private fun undoReset() {
        val bytes = resetUndoBytes ?: return
        viewModelScope.launch {
            machine.update { it.copy(step = BackupStep.Applying, notice = null) }
            val undone = guarded {
                when (val read = withContext(worker) { BackupCodec.parse(bytes) }) {
                    is BackupRefused -> error("undo snapshot unreadable")

                    is BackupReady -> when (val outcome = planned(read, setOf(BackupSection.SETTINGS))) {
                        is ImportRefused -> error("undo plan refused")
                        is ImportSummary -> applier.apply(outcome.plan)
                    }
                }
            }
            if (undone.isSuccess) resetUndoBytes = null
            machine.update {
                it.copy(step = BackupStep.Idle, notice = if (undone.isSuccess) null else BackupNotice.UndoFailed)
            }
            refreshUndoImport()
        }
    }

    private fun forget() {
        planning?.cancel()
        planning = null
        ready = null
        plan = null
        selected = BackupSection.entries.toSet()
        pendingExportUri = null
        pendingImportBytes?.fill(0)
        pendingImportBytes = null
        machine.update { it.copy(step = BackupStep.Idle) }
    }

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
