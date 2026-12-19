package dev.sebesta.dastlauncher.core.datastore.internal

import java.io.File

internal class InstallIdFile(private val noBackupDir: File) {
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
