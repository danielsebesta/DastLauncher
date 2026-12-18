package dev.sebesta.dastlauncher.feature.settings.backup

import android.content.ContentResolver
import android.content.Context
import android.content.ContextWrapper
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.data.backup.BackupCodec
import dev.sebesta.dastlauncher.data.backup.EncryptedBackupCodec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.FileNotFoundException
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import javax.inject.Inject

/**
 * [BackupDocuments] over the system's document providers, for the URI the save and open pickers return.
 *
 * The document is never deleted here, whatever stops a read or a write. The save picker hands back an existing file
 * when the user agrees to write over one, and nothing tells that file from one the picker has just made: it can be
 * the only backup there is (flow adapted from ark-launcher's DocumentExport.kt and DocumentWrite.kt).
 */
internal class ResolverBackupDocuments @Inject constructor(
    @ApplicationContext context: Context,
) : BackupDocuments {
    private val resolver: ContentResolver = context.contentResolver

    /** The resolver a test already has, wrapped so the primary constructor above stays the only way in. */
    internal constructor(resolver: ContentResolver) : this(ResolverContext(resolver))

    private class ResolverContext(resolver: ContentResolver) : ContextWrapper(null) {
        private val contentResolver: ContentResolver = resolver

        override fun getContentResolver(): ContentResolver = contentResolver
    }

    @Suppress("TooGenericExceptionCaught")
    override suspend fun read(uri: Uri): ByteArray = withContext(Dispatchers.IO) {
        try {
            val stream = openOrNull { resolver.openInputStream(uri) } ?: throw IOException("No document to read")
            stream.use { input -> input.readAtMost() }
        } catch (failure: RuntimeException) {
            // A stream that fails mid-read (an unregistered or revoked document) reads as an unreadable file.
            throw IOException("The document cannot be read", failure)
        }
    }

    override suspend fun write(uri: Uri, bytes: ByteArray): Unit = withContext(Dispatchers.IO) {
        val stream = openForWrite(uri) ?: throw IOException("No document to write")
        stream.use { output -> output.write(bytes) }
    }

    /**
     * "wt" truncates, which a provider is not obliged to accept: writing over a longer earlier backup with "w" leaves
     * the old file's tail after the new JSON. A provider that refuses the mode gets the plain write.
     */
    private fun openForWrite(uri: Uri): OutputStream? =
        openOrNull { resolver.openOutputStream(uri, TRUNCATE_MODE) } ?: openOrNull { resolver.openOutputStream(uri) }

    /**
     * The stream a provider answers with, or none when it has none. A missing document, a grant it took back, a mode
     * it does not implement and a call it does not support all read as no stream: the caller turns that into the
     * [IOException] it promises.
     */
    private fun <T : Any> openOrNull(open: () -> T?): T? =
        try {
            open()
        } catch (_: FileNotFoundException) {
            null
        } catch (_: IllegalArgumentException) {
            null
        } catch (_: SecurityException) {
            null
        } catch (_: UnsupportedOperationException) {
            null
        }
}

/**
 * [this] up to the document ceiling plus the encrypted form's header and GCM tag, plus one byte:
 * one byte over is enough to refuse the file, and a backup whose plaintext sits exactly on the
 * ceiling still reads back once encrypted. The plaintext ceiling itself is enforced by the parser.
 */
private fun InputStream.readAtMost(): ByteArray {
    val ceiling = DOCUMENT_READ_CEILING_BYTES
    val buffer = ByteArray(READ_CHUNK_BYTES)
    val out = ByteArrayOutputStream()
    while (out.size() <= ceiling) {
        val read = read(buffer)
        if (read < 0) break
        val allowed = minOf(read, ceiling + 1 - out.size())
        out.write(buffer, 0, allowed)
    }
    return out.toByteArray()
}

private const val GCM_TAG_BYTES: Int = 16

/**
 * The most this reader returns: the plaintext ceiling plus the encrypted form's header and GCM tag,
 * so a backup whose plaintext sits exactly on the ceiling still reads back once encrypted. Callers
 * treat anything above it as oversized.
 */
internal const val DOCUMENT_READ_CEILING_BYTES: Int =
    BackupCodec.MAX_DOCUMENT_BYTES + EncryptedBackupCodec.HEADER_BYTES + GCM_TAG_BYTES

private const val TRUNCATE_MODE: String = "wt"
private const val READ_CHUNK_BYTES: Int = 64 * 1024
