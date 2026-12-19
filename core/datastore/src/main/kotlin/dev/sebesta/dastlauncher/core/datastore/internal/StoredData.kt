package dev.sebesta.dastlauncher.core.datastore.internal

import java.io.File

internal class StoredData(
    private val directories: List<File>,
    private val kept: File,
) {
    fun delete() {
        directories.forEach { directory ->
            directory.listFiles()?.forEach { child ->
                if (!kept.startsWith(child)) {
                    child.deleteRecursively()
                }
            }
        }
    }
}
