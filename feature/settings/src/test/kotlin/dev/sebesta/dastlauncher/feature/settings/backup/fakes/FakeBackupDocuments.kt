package dev.sebesta.dastlauncher.feature.settings.backup.fakes

import android.net.Uri
import dev.sebesta.dastlauncher.feature.settings.backup.BackupDocuments

/** The document provider a test needs: bytes in memory, and a record of what was asked of it. */
internal class FakeBackupDocuments : BackupDocuments {
    val written = mutableMapOf<Uri, ByteArray>()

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
}
