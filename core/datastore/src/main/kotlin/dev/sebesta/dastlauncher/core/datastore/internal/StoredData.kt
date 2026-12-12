package dev.sebesta.dastlauncher.core.datastore.internal

import java.io.File

/**
 * Everything DastLauncher wrote to its data directory, which settings rule 68 deletes when the data came from
 * another install.
 *
 * [kept] is left in place: it is the open settings store, and deleting its file from under the store would let its
 * in-memory copy be written back. The registry clears the values through the store instead.
 */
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
