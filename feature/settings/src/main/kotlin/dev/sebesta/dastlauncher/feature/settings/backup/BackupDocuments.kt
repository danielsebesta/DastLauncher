package dev.sebesta.dastlauncher.feature.settings.backup

import android.net.Uri

/**
 * The picked document's bytes, and nothing else. The system's document providers answer it in production, and a test
 * gives its own: no provider is started for a unit test.
 */
internal interface BackupDocuments {
    /**
     * The document at [uri], cut at one byte over the format's ceiling so an oversized file is refused instead of
     * buffered (settings spec rule 50).
     */
    suspend fun read(uri: Uri): ByteArray

    /** Writes [bytes] as the whole document at [uri]; an older, longer file is truncated, never left with a tail. */
    suspend fun write(uri: Uri, bytes: ByteArray)
}
