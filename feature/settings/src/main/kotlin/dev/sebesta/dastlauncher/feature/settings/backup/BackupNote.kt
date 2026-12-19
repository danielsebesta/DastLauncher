package dev.sebesta.dastlauncher.feature.settings.backup

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.data.backup.BackupCodec

@Immutable
internal sealed interface BackupNote {
    data object NewerVersion : BackupNote

    data object AppsMayBeInstalling : BackupNote

    data object SearchButtonRepaired : BackupNote

    data object LabelsRepaired : BackupNote

    data class Raw(val text: String) : BackupNote
}

internal fun backupNotes(texts: List<String>): List<BackupNote> = texts.map { text ->
    when (text) {
        BackupCodec.NEWER_VERSION_WARNING -> BackupNote.NewerVersion
        BackupCodec.MAY_STILL_BE_INSTALLING -> BackupNote.AppsMayBeInstalling
        BackupCodec.REPAIR_SEARCH_BUTTON -> BackupNote.SearchButtonRepaired
        BackupCodec.REPAIR_LABELS -> BackupNote.LabelsRepaired
        else -> BackupNote.Raw(text)
    }
}
