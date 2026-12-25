package dev.sebesta.dastlauncher.feature.settings.backup

import android.content.ContentProvider
import android.content.ContentResolver
import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.os.Bundle
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.data.backup.BackupCodec
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException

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
        val huge = ByteArray(DOCUMENT_READ_CEILING_BYTES + 10) { it.toByte() }
        shadowOf(resolver).registerInputStream(uri, ByteArrayInputStream(huge))

        assertEquals(DOCUMENT_READ_CEILING_BYTES + 1, documents.read(uri).size)
    }

    @Test
    fun anEmptyDocumentIsTakenAwayAgain() = runTest {
        val provider = registerProvider()
        shadowOf(resolver).registerInputStream(uri, ByteArrayInputStream(ByteArray(0)))

        documents.discardIfEmpty(uri)

        assertEquals(listOf("android:deleteDocument"), provider.calls)
    }

    @Test
    fun aDocumentWithContentIsNeverDeleted() = runTest {
        val provider = registerProvider()
        shadowOf(resolver).registerInputStream(uri, ByteArrayInputStream(byteArrayOf(7)))

        documents.discardIfEmpty(uri)

        assertTrue(provider.calls.isEmpty())
    }

    private fun registerProvider(): RecordingProvider =
        Robolectric.buildContentProvider(RecordingProvider::class.java).create("test").get()

    class RecordingProvider : ContentProvider() {
        val calls = mutableListOf<String>()

        override fun onCreate(): Boolean = true

        override fun call(method: String, arg: String?, extras: Bundle?): Bundle? {
            calls += method
            return Bundle.EMPTY
        }

        override fun query(
            uri: Uri,
            projection: Array<out String>?,
            selection: String?,
            selectionArgs: Array<out String>?,
            sortOrder: String?,
        ): Cursor? = null

        override fun getType(uri: Uri): String? = null

        override fun insert(uri: Uri, values: ContentValues?): Uri? = null

        override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0

        override fun update(
            uri: Uri,
            values: ContentValues?,
            selection: String?,
            selectionArgs: Array<out String>?,
        ): Int = 0
    }
}
