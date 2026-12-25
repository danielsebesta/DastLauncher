package dev.sebesta.dastlauncher.feature.settings.backup

import android.net.Uri
import dev.sebesta.dastlauncher.data.backup.BackupSection

internal sealed interface BackupEvent {
    data object ExportRequested : BackupEvent

    data class ExportTargetChosen(val uri: Uri) : BackupEvent

    data object ExportCancelled : BackupEvent

    data class ExportPasswordConfirmed(val password: CharArray?) : BackupEvent

    data object ExportPasswordCancelled : BackupEvent

    data class ImportPasswordConfirmed(val password: CharArray) : BackupEvent

    data object ImportPasswordCancelled : BackupEvent

    data object ImportRequested : BackupEvent

    data class ImportSourceChosen(val uri: Uri) : BackupEvent

    data object ImportCancelled : BackupEvent

    data class SectionToggled(val section: BackupSection) : BackupEvent

    data object RestoreConfirmed : BackupEvent

    data object RestoreCancelled : BackupEvent

    data object ChooseAnotherFileRequested : BackupEvent

    data object Dismissed : BackupEvent

    data object NoticeShown : BackupEvent

    data object PickerMissing : BackupEvent

    data object ResetRequested : BackupEvent

    data object ResetConfirmed : BackupEvent

    data object ResetCancelled : BackupEvent

    data object UndoResetRequested : BackupEvent

    data object UndoImportRequested : BackupEvent
}
