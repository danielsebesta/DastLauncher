package dev.sebesta.dastlauncher.feature.settings.backup.fakes

import android.net.Uri
import dev.sebesta.dastlauncher.feature.settings.backup.BackupDocuments

internal class FakeBackupDocuments : BackupDocuments {
    val written = mutableMapOf<Uri, ByteArray>()

    val discarded = mutableListOf<Uri>()

    var toRead: ByteArray = ByteArray(0)

    var readFailure: Throwable? = null

    var writeFailure: Throwable? = null

    var reads: Int = 0
        private set

    override suspend fun read(uri: Uri): ByteArray {
        reads += 1
        readFailure?.let { throw it }
        return toRead
    }

    override suspend fun write(uri: Uri, bytes: ByteArray) {
        writeFailure?.let { throw it }
        written[uri] = bytes
    }

    override suspend fun discardIfEmpty(uri: Uri) {
        discarded += uri
    }
}
