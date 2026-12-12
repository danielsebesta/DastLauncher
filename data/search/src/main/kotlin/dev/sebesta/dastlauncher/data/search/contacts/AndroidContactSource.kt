package dev.sebesta.dastlauncher.data.search.contacts

import android.content.ContentResolver
import android.content.Context
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.ContactsContract
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject

/**
 * Reads the personal profile's contacts from [ContactsContract]: the display name in both orders and the main phone
 * number. Work-profile contacts are not searched in 1.0 (rule 61), and their directory URIs are never used.
 */
internal class AndroidContactSource @Inject constructor(
    @ApplicationContext private val context: Context,
) : ContactSource {
    private val resolver: ContentResolver get() = context.contentResolver

    override val changes: Flow<Unit> = callbackFlow {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                trySend(Unit)
            }
        }
        resolver.registerContentObserver(ContactsContract.Contacts.CONTENT_URI, true, observer)
        awaitClose { resolver.unregisterContentObserver(observer) }
    }

    override fun read(): List<ContactRecord> {
        val numbers = mainNumbers()
        val records = ArrayList<ContactRecord>()
        resolver.query(ContactsContract.Contacts.CONTENT_URI, CONTACT_PROJECTION, null, null, null)?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(ContactsContract.Contacts._ID)
            val keyColumn = cursor.getColumnIndexOrThrow(ContactsContract.Contacts.LOOKUP_KEY)
            val nameColumn = cursor.getColumnIndexOrThrow(ContactsContract.Contacts.DISPLAY_NAME_PRIMARY)
            val otherColumn = cursor.getColumnIndexOrThrow(ContactsContract.Contacts.DISPLAY_NAME_ALTERNATIVE)
            while (cursor.moveToNext()) {
                val name = cursor.getString(nameColumn)
                val lookupKey = cursor.getString(keyColumn)
                if (name.isNullOrBlank() || lookupKey == null) continue
                val other = cursor.getString(otherColumn)?.takeIf { it.isNotBlank() && it != name }
                val contactId = cursor.getLong(idColumn)
                records += ContactRecord(
                    lookupUri = ContactsContract.Contacts.getLookupUri(contactId, lookupKey).toString(),
                    name = name,
                    familyFirst = other,
                    number = numbers[contactId],
                    lookupKey = lookupKey,
                )
            }
        }
        return records
    }

    /** The number to show for each contact: its primary one when it has one, the first stored one otherwise. */
    private fun mainNumbers(): Map<Long, String> {
        val numbers = HashMap<Long, String>()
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
        return numbers
    }

    private companion object {
        val CONTACT_PROJECTION = arrayOf(
            ContactsContract.Contacts._ID,
            ContactsContract.Contacts.LOOKUP_KEY,
            ContactsContract.Contacts.DISPLAY_NAME_PRIMARY,
            ContactsContract.Contacts.DISPLAY_NAME_ALTERNATIVE,
        )

        val NUMBER_PROJECTION = arrayOf(
            ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
            ContactsContract.CommonDataKinds.Phone.NUMBER,
            ContactsContract.CommonDataKinds.Phone.IS_PRIMARY,
        )
    }
}
