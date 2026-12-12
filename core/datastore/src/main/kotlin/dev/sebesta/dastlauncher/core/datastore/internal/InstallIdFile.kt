package dev.sebesta.dastlauncher.core.datastore.internal

import java.io.File

/**
 * The reference copy of the install ID, in the directory the platform excludes from automatic backup
 * (settings rule 66).
 */
internal class InstallIdFile(private val noBackupDir: File) {
    /** The stored ID, or null when the file is missing or holds nothing usable. */
    fun read(): String? = File(noBackupDir, FILE_NAME)
        .takeIf { it.isFile }
        ?.readText()
        ?.trim()
        ?.takeIf { it.isNotEmpty() }

    fun write(installId: String) {
        noBackupDir.mkdirs()
        File(noBackupDir, FILE_NAME).writeText(installId)
    }

    companion object {
        const val FILE_NAME = "install-id"
    }
}
