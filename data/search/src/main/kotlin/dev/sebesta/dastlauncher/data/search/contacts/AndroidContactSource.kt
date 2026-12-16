package dev.sebesta.dastlauncher.data.search.contacts

import android.content.ContentResolver
import android.content.Context
import android.content.pm.PackageManager
import android.database.ContentObserver
import android.database.Cursor
import android.os.Handler
import android.os.Looper
import android.provider.ContactsContract
import androidx.core.net.toUri
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.data.search.ContactPhotoOpener
import dev.sebesta.dastlauncher.data.search.ContactsPermission
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.io.FileNotFoundException
import java.io.InputStream
import javax.inject.Inject

/**
 * Reads the personal profile's contacts from [ContactsContract]: the display name in both orders, the main phone
 * number and the optional photo reference. Work-profile contacts are not searched in 1.0 (rule 61), and their
 * directory URIs are never used.
 */
internal class AndroidContactSource @Inject constructor(
    @ApplicationContext private val context: Context,
) : ContactSource,
    ContactPhotoOpener {
    private val resolver: ContentResolver get() = context.contentResolver

    override val changes: Flow<Unit> = callbackFlow {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                trySend(Unit)
            }
        }
        val watchesContacts = watchContacts(observer)
        awaitClose { if (watchesContacts) resolver.unregisterContentObserver(observer) }
    }

    private fun hasContactsPermission(): Boolean =
        context.checkSelfPermission(ContactsPermission.PERMISSION) == PackageManager.PERMISSION_GRANTED

    /**
     * Observing (and opening) the contacts provider needs `READ_CONTACTS`; without it the provider throws
     * `SecurityException` and search would crash, so the observer is only registered once the permission is granted.
     * This is defense in depth behind `ContactsProvider`, which only subscribes while granted.
     */
    private fun watchContacts(observer: ContentObserver): Boolean {
        if (!hasContactsPermission()) return false
        return try {
            resolver.registerContentObserver(ContactsContract.Contacts.CONTENT_URI, true, observer)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    override fun read(): List<ContactRecord> {
        if (!hasContactsPermission()) return emptyList()
        return try {
            readWithPermission()
        } catch (_: SecurityException) {
            emptyList()
        }
    }

    private fun readWithPermission(): List<ContactRecord> {
        val numbers = mainNumbers()
        val records = ArrayList<ContactRecord>()
        resolver.query(ContactsContract.Contacts.CONTENT_URI, CONTACT_PROJECTION, null, null, null)?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(ContactsContract.Contacts._ID)
            val keyColumn = cursor.getColumnIndexOrThrow(ContactsContract.Contacts.LOOKUP_KEY)
            val nameColumn = cursor.getColumnIndexOrThrow(ContactsContract.Contacts.DISPLAY_NAME_PRIMARY)
            val otherColumn = cursor.getColumnIndexOrThrow(ContactsContract.Contacts.DISPLAY_NAME_ALTERNATIVE)
            val photoIdColumn = cursor.getColumnIndex(ContactsContract.Contacts.PHOTO_ID)
            val photoThumbnailColumn = cursor.getColumnIndex(ContactsContract.Contacts.PHOTO_THUMBNAIL_URI)
            val photoUriColumn = cursor.getColumnIndex(ContactsContract.Contacts.PHOTO_URI)
            while (cursor.moveToNext()) {
                val name = cursor.getString(nameColumn)
                val lookupKey = cursor.getString(keyColumn)
                if (name.isNullOrBlank() || lookupKey == null) continue
                val other = cursor.getString(otherColumn)?.takeIf { it.isNotBlank() && it != name }
                val contactId = cursor.getLong(idColumn)
                val photoId = cursor.positiveLongOrNull(photoIdColumn)?.toString()
                val photoUri = cursor.nonBlankStringOrNull(photoThumbnailColumn)
                    ?: cursor.nonBlankStringOrNull(photoUriColumn)
                records += ContactRecord(
                    lookupUri = ContactsContract.Contacts.getLookupUri(contactId, lookupKey).toString(),
                    name = name,
                    familyFirst = other,
                    number = numbers[contactId],
                    lookupKey = lookupKey,
                    photoUri = photoUri,
                    photoId = photoId,
                )
            }
        }
        return records
    }

    override fun open(photoUri: String): InputStream? {
        if (photoUri.isBlank() || !hasContactsPermission()) return null
        return try {
            resolver.openInputStream(photoUri.toUri())
        } catch (_: SecurityException) {
            null
        } catch (_: FileNotFoundException) {
            null
        } catch (_: IllegalArgumentException) {
            null
        }
    }

    /** The number to show for each contact: its primary one when it has one, the first stored one otherwise. */
    private fun mainNumbers(): Map<Long, String> {
        if (!hasContactsPermission()) return emptyMap()
        val numbers = HashMap<Long, String>()
        try {
            resolver.query(ContactsContract.CommonDataKinds.Phone.CONTENT_URI, NUMBER_PROJECTION, null, null, null)
                ?.use { cursor ->
                    val contactColumn = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.CONTACT_ID)
                    val numberColumn = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER)
                    val primaryColumn = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.IS_PRIMARY)
                    while (cursor.moveToNext()) {
                        val contactId = cursor.getLong(contactColumn)
                        val number = cursor.getString(numberColumn)?.takeIf { it.isNotBlank() } ?: continue
                        if (cursor.getInt(primaryColumn) == 1 || contactId !in numbers) numbers[contactId] = number
                    }
                }
        } catch (_: SecurityException) {
            return emptyMap()
        }
        return numbers
    }

    private companion object {
        val CONTACT_PROJECTION = arrayOf(
            ContactsContract.Contacts._ID,
            ContactsContract.Contacts.LOOKUP_KEY,
            ContactsContract.Contacts.DISPLAY_NAME_PRIMARY,
            ContactsContract.Contacts.DISPLAY_NAME_ALTERNATIVE,
            ContactsContract.Contacts.PHOTO_ID,
            ContactsContract.Contacts.PHOTO_THUMBNAIL_URI,
            ContactsContract.Contacts.PHOTO_URI,
        )

        val NUMBER_PROJECTION = arrayOf(
            ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
            ContactsContract.CommonDataKinds.Phone.NUMBER,
            ContactsContract.CommonDataKinds.Phone.IS_PRIMARY,
        )
    }
}

private fun Cursor.positiveLongOrNull(columnIndex: Int): Long? {
    if (columnIndex < 0 || isNull(columnIndex)) return null
    return getLong(columnIndex).takeIf { it > 0L }
}

private fun Cursor.nonBlankStringOrNull(columnIndex: Int): String? {
    if (columnIndex < 0 || isNull(columnIndex)) return null
    return getString(columnIndex)?.takeIf { it.isNotBlank() }
}
