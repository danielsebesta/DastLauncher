package dev.sebesta.dastlauncher.core.datastore

import dev.sebesta.dastlauncher.core.datastore.internal.SettingsInstallId
import java.io.File

/** The settings store as a file of `key=value` lines, so a test reads and writes one plain file. */
internal class FakeSettingsStore(private val file: File) : SettingsInstallId {
    override suspend fun installId(): String? = read()[INSTALL_ID]

    override suspend fun writeInstallId(installId: String) {
        write(read() + (INSTALL_ID to installId))
    }

    override suspend fun replaceWith(installId: String) {
        write(mapOf(INSTALL_ID to installId))
    }

    fun read(): Map<String, String> = file
        .takeIf { it.isFile }
        ?.readLines()
        ?.filter { it.contains('=') }
        ?.associate { it.substringBefore('=') to it.substringAfter('=') }
        .orEmpty()

    fun write(values: Map<String, String>) {
        file.parentFile?.mkdirs()
        file.writeText(values.entries.joinToString("\n") { "${it.key}=${it.value}" })
    }

    companion object {
        const val INSTALL_ID = "install_id"
        const val THEME = "theme"
    }
}
