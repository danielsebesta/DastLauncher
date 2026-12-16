package dev.sebesta.dastlauncher.data.search.contacts

import android.content.ContentProvider
import android.content.ContentValues
import android.content.Context
import android.content.pm.ProviderInfo
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.ContactsContract
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.data.search.ContactsPermission
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowApplication
import org.robolectric.shadows.ShadowContentResolver
import java.io.File
import java.io.FileNotFoundException

/**
 * Without `READ_CONTACTS` the contacts provider throws `SecurityException` when opened (observed live on a Poco
 * X3 Pro while typing in search). The source must degrade to "no contacts" and ignore photo streams instead of
 * crashing.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "en-rGB")
internal class AndroidContactSourceTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val shadow: ShadowApplication =
        shadowOf(ApplicationProvider.getApplicationContext<android.app.Application>())

    @Test
    fun `reading without the permission returns no contacts instead of throwing`() {
        shadow.denyPermissions(ContactsPermission.PERMISSION)
        val source = AndroidContactSource(context)

        assertEquals(emptyList<ContactRecord>(), source.read())
    }

    @Test
    fun `collecting changes without the permission does not throw and never emits`() = runTest {
        shadow.denyPermissions(ContactsPermission.PERMISSION)
        val source = AndroidContactSource(context)

        val emission = withTimeoutOrNull(100) { source.changes.first() }

        assertNull(emission)
    }

    @Test
    fun `denying the permission after granting it makes reading return no contacts`() {
        val source = AndroidContactSource(context)

        shadow.grantPermissions(ContactsPermission.PERMISSION)
        shadow.denyPermissions(ContactsPermission.PERMISSION)

        assertEquals(emptyList<ContactRecord>(), source.read())
    }

    @Test
    fun `photo stream is ignored without the permission`() {
        val photoFile = File(context.cacheDir, "test-contact-photo.png").apply {
            writeBytes(byteArrayOf(1, 2, 3, 4))
        }
        val provider = FakeContactsProvider(photoFile = photoFile).register(context)
        shadow.denyPermissions(ContactsPermission.PERMISSION)
        val source = AndroidContactSource(context)

        val stream = source.open("content://${ContactsContract.AUTHORITY}/contacts/1/photo")

        assertNull(stream)
        assertEquals(0, provider.fileOpens)
        photoFile.delete()
    }

    @Test
    fun `reading with permission populates photo URI and photo id and opens readable photo stream`() {
        val expectedBytes = byteArrayOf(10, 20, 30, 40)
        val photoFile = File(context.cacheDir, "test-contact-photo-ok.png").apply {
            writeBytes(expectedBytes)
        }
        val thumbUri = "content://${ContactsContract.AUTHORITY}/contacts/1/photo"
        val displayUri = "content://${ContactsContract.AUTHORITY}/contacts/2/display_photo"
        val provider = FakeContactsProvider(
            photoFile = photoFile,
            rows = listOf(
                ContactRow(1L, "k1", "Petr Novák", "Novák Petr", 99L, thumbUri, null),
                ContactRow(2L, "k2", "Eva Malá", null, 100L, null, displayUri),
                ContactRow(3L, "k3", "Jan Dvořák", null, 0L, null, null),
            ),
        ).register(context)
        shadow.grantPermissions(ContactsPermission.PERMISSION)
        val source = AndroidContactSource(context)

        val records = source.read()

        assertEquals(3, records.size)
        assertEquals(thumbUri, records[0].photoUri)
        assertEquals("99", records[0].photoId)
        assertEquals(displayUri, records[1].photoUri)
        assertEquals("100", records[1].photoId)
        assertNull(records[2].photoUri)
        assertNull(records[2].photoId)

        val opened = source.open(thumbUri)
        assertNotNull(opened)
        assertArrayEquals(expectedBytes, opened!!.use { it.readBytes() })
        assertEquals(1, provider.fileOpens)

        // ContactRecord.toString() must redact all contact details including photo URI.
        val printed = records[0].toString()
        assertFalse(printed.contains("Petr"))
        assertFalse(printed.contains(thumbUri))
        photoFile.delete()
    }

    @Test
    fun `missing or throwing photo stream returns null instead of crashing`() {
        FakeContactsProvider(photoFile = null, throwSecurityOnOpen = false).register(context)
        shadow.grantPermissions(ContactsPermission.PERMISSION)
        val source = AndroidContactSource(context)

        assertNull(source.open("content://${ContactsContract.AUTHORITY}/contacts/missing/photo"))
        assertNull(source.open(""))

        FakeContactsProvider(photoFile = null, throwSecurityOnOpen = true).register(context)
        assertNull(source.open("content://${ContactsContract.AUTHORITY}/contacts/denied/photo"))
    }

    private fun FakeContactsProvider.register(context: Context): FakeContactsProvider = apply {
        attachInfo(context, ProviderInfo().apply { authority = ContactsContract.AUTHORITY })
        ShadowContentResolver.registerProviderInternal(ContactsContract.AUTHORITY, this)
    }

    private data class ContactRow(
        val id: Long,
        val lookupKey: String,
        val name: String,
        val altName: String?,
        val photoId: Long,
        val thumbUri: String?,
        val photoUri: String?,
    )

    private class FakeContactsProvider(
        private val photoFile: File? = null,
        private val rows: List<ContactRow> = emptyList(),
        private val throwSecurityOnOpen: Boolean = false,
    ) : ContentProvider() {
        var fileOpens = 0
            private set

        override fun onCreate(): Boolean = true

        override fun query(
            uri: Uri,
            projection: Array<out String>?,
            selection: String?,
            selectionArgs: Array<out String>?,
            sortOrder: String?,
        ): Cursor? {
            if (uri == ContactsContract.Contacts.CONTENT_URI) {
                val cursor = MatrixCursor(
                    arrayOf(
                        ContactsContract.Contacts._ID,
                        ContactsContract.Contacts.LOOKUP_KEY,
                        ContactsContract.Contacts.DISPLAY_NAME_PRIMARY,
                        ContactsContract.Contacts.DISPLAY_NAME_ALTERNATIVE,
                        ContactsContract.Contacts.PHOTO_ID,
                        ContactsContract.Contacts.PHOTO_THUMBNAIL_URI,
                        ContactsContract.Contacts.PHOTO_URI,
                    ),
                )
                rows.forEach { row ->
                    cursor.addRow(
                        arrayOf<Any?>(
                            row.id,
                            row.lookupKey,
                            row.name,
                            row.altName,
                            row.photoId,
                            row.thumbUri,
                            row.photoUri,
                        ),
                    )
                }
                return cursor
            }
            return MatrixCursor(
                arrayOf(
                    ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
                    ContactsContract.CommonDataKinds.Phone.NUMBER,
                    ContactsContract.CommonDataKinds.Phone.IS_PRIMARY,
                ),
            )
        }

        override fun openFile(uri: Uri, mode: String): ParcelFileDescriptor {
            fileOpens++
            if (throwSecurityOnOpen) throw SecurityException("denied")
            val file = photoFile ?: throw FileNotFoundException("missing")
            return ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
        }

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
