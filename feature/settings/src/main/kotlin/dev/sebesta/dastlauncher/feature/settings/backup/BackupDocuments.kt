package dev.sebesta.dastlauncher.feature.settings.backup

import android.net.Uri

internal interface BackupDocuments {
    suspend fun read(uri: Uri): ByteArray

    suspend fun write(uri: Uri, bytes: ByteArray)

    suspend fun discardIfEmpty(uri: Uri)
}
