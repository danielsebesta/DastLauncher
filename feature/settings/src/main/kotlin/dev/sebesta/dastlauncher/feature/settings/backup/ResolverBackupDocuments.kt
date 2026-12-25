package dev.sebesta.dastlauncher.feature.settings.backup

import android.content.ContentResolver
import android.content.Context
import android.content.ContextWrapper
import android.net.Uri
import android.provider.DocumentsContract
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

internal class ResolverBackupDocuments @Inject constructor(
    @ApplicationContext context: Context,
) : BackupDocuments {
    private val resolver: ContentResolver = context.contentResolver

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
            throw IOException("The document cannot be read", failure)
        }
    }

    override suspend fun write(uri: Uri, bytes: ByteArray): Unit = withContext(Dispatchers.IO) {
        val stream = openForWrite(uri) ?: throw IOException("No document to write")
        stream.use { output -> output.write(bytes) }
    }

    override suspend fun discardIfEmpty(uri: Uri): Unit = withContext(Dispatchers.IO) {
        val isEmpty = openOrNull { resolver.openInputStream(uri) }?.use { it.read() < 0 } == true
        if (isEmpty) openOrNull { DocumentsContract.deleteDocument(resolver, uri) }
    }

    private fun openForWrite(uri: Uri): OutputStream? =
        openOrNull { resolver.openOutputStream(uri, TRUNCATE_MODE) } ?: openOrNull { resolver.openOutputStream(uri) }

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

internal const val DOCUMENT_READ_CEILING_BYTES: Int =
    BackupCodec.MAX_DOCUMENT_BYTES + EncryptedBackupCodec.HEADER_BYTES + GCM_TAG_BYTES

private const val TRUNCATE_MODE: String = "wt"
private const val READ_CHUNK_BYTES: Int = 64 * 1024
