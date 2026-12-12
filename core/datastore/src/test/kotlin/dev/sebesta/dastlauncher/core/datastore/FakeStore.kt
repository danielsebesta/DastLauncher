package dev.sebesta.dastlauncher.core.datastore

import java.io.File

/** A store that records how often it was reset, and deletes [file] when it has one. */
internal class FakeStore(
    override val name: String,
    private val file: File? = null,
    private val failure: Exception? = null,
    private val onReset: () -> Unit = {},
) : ResettableStore {
    var resets = 0
        private set

    override suspend fun reset() {
        resets++
        failure?.let { throw it }
        file?.delete()
        onReset()
    }
}
