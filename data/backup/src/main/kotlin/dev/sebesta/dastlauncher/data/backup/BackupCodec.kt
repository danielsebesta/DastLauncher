package dev.sebesta.dastlauncher.data.backup

import dev.sebesta.dastlauncher.data.backup.internal.decodeBackup
import dev.sebesta.dastlauncher.data.backup.internal.encodeBackup
import dev.sebesta.dastlauncher.data.backup.internal.exportBackup
import dev.sebesta.dastlauncher.data.backup.internal.planBackupImport

/**
 * Reads and writes the versioned backup document.
 * Planning an import and deciding whether an install was transferred take only the arguments given here.
 */
object BackupCodec {
    const val FORMAT_NAME: String = "dastlauncher-backup"
    const val FORMAT_VERSION: Int = 1

    /** The spec's 5 MB ceiling, counted in bytes. A file of this size is still accepted. */
    const val MAX_DOCUMENT_BYTES: Int = 5 * 1024 * 1024

    const val APP_LIST_NOT_LOADED: String = "Your app list hasn't loaded yet"
    const val NEWER_VERSION_WARNING: String = "Some settings from a newer version will be skipped"
    const val MAY_STILL_BE_INSTALLING: String =
        "Some apps may still be installing. Importing this file again later is safe."
    const val REPAIR_SEARCH_BUTTON: String = "Swipe up opens search again"
    const val MISSING_SECTIONS_WARNING: String =
        "Some sections are missing from this file; replacing them clears what is on this phone"
    const val REPAIR_LABELS: String = "Labels turned on"

    fun serialise(document: BackupDocument): String = encodeBackup(document)

    fun parse(bytes: ByteArray): BackupRead = decodeBackup(bytes)

    fun export(request: ExportRequest): BackupDocument = exportBackup(request)

    fun planImport(request: ImportRequest): ImportOutcome = planBackupImport(request)

    fun installOrigin(markerPresent: Boolean, storedDataPresent: Boolean): InstallOrigin = when {
        markerPresent -> InstallOrigin.LOCAL
        storedDataPresent -> InstallOrigin.TRANSFERRED
        else -> InstallOrigin.FRESH
    }
}
