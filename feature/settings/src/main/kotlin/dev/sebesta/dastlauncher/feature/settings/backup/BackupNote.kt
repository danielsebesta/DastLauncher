package dev.sebesta.dastlauncher.feature.settings.backup

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.data.backup.BackupCodec

/**
 * A line the codec itself says: a warning before a restore, or a repair it made to the imported settings
 * (settings spec rules 54, 55 and 62). The codec's constants are the only texts known here.
 */
@Immutable
internal sealed interface BackupNote {
    /** The file comes from a newer format version and the rest of it applies (rule 54). */
    data object NewerVersion : BackupNote

    /** Fewer than half the apps the file names are installed, so the import may be early (rule 55). */
    data object AppsMayBeInstalling : BackupNote

    /** The search button was turned on so settings could not be locked out (rule 38). */
    data object SearchButtonRepaired : BackupNote

    /** Labels were turned on so an app list could not be left with no name to read. */
    data object LabelsRepaired : BackupNote

    /** A text this version does not know, shown as the codec wrote it. */
    data class Raw(val text: String) : BackupNote
}

/** [texts] as notes: the codec's constants this version knows, and anything else exactly as it came. */
internal fun backupNotes(texts: List<String>): List<BackupNote> = texts.map { text ->
    when (text) {
        BackupCodec.NEWER_VERSION_WARNING -> BackupNote.NewerVersion
        BackupCodec.MAY_STILL_BE_INSTALLING -> BackupNote.AppsMayBeInstalling
        BackupCodec.REPAIR_SEARCH_BUTTON -> BackupNote.SearchButtonRepaired
        BackupCodec.REPAIR_LABELS -> BackupNote.LabelsRepaired
        else -> BackupNote.Raw(text)
    }
}
