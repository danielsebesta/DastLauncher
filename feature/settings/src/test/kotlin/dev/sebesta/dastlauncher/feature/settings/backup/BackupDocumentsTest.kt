package dev.sebesta.dastlauncher.feature.settings.backup

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.data.backup.BackupCodec
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException

/**
 * [ResolverBackupDocuments] against Robolectric's content resolver shadow: the streams the system's document
 * providers would answer with, and no provider started.
 */
@RunWith(RobolectricTestRunner::class)
class BackupDocumentsTest {
    private val resolver: ContentResolver =
        ApplicationProvider.getApplicationContext<Context>().contentResolver

    private val documents = ResolverBackupDocuments(resolver)

    private val uri: Uri = Uri.parse("content://test/documents/backup.json")

    @Test
    fun aWritePutsExactlyTheGivenBytesOnTheDocumentsStream() = runTest {
        val stream = ByteArrayOutputStream()
        shadowOf(resolver).registerOutputStream(uri, stream)

        documents.write(uri, byteArrayOf(1, 2, 3))

        assertArrayEquals(byteArrayOf(1, 2, 3), stream.toByteArray())
    }

    @Test
    fun aReadReturnsTheDocumentsBytes() = runTest {
        shadowOf(resolver).registerInputStream(uri, ByteArrayInputStream(byteArrayOf(4, 5)))

        assertArrayEquals(byteArrayOf(4, 5), documents.read(uri))
    }

    @Test
    fun aReadOfADocumentTheProviderDoesNotHaveFails() = runTest {
        assertThrows(IOException::class.java) {
            kotlinx.coroutines.runBlocking { documents.read(uri) }
        }
    }

    @Test
    fun anOversizedReadIsCutOneByteOverTheCeiling() = runTest {
        val huge = ByteArray(BackupCodec.MAX_DOCUMENT_BYTES + 10) { it.toByte() }
        shadowOf(resolver).registerInputStream(uri, ByteArrayInputStream(huge))

        assertEquals(BackupCodec.MAX_DOCUMENT_BYTES + 1, documents.read(uri).size)
    }
}
