package dev.sebesta.dastlauncher.data.search.provider

import dev.sebesta.dastlauncher.data.search.ContactsPermission
import dev.sebesta.dastlauncher.data.search.EntryResult
import dev.sebesta.dastlauncher.data.search.SearchProvider
import dev.sebesta.dastlauncher.data.search.SearchQuery
import dev.sebesta.dastlauncher.data.search.contacts.ContactRecord
import dev.sebesta.dastlauncher.data.search.contacts.ContactSource
import dev.sebesta.dastlauncher.data.search.support.withTransliteration
import dev.sebesta.dastlauncher.data.usage.InMemoryUsageStore
import dev.sebesta.dastlauncher.data.usage.UsageKind
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Contacts in search: the permission, both name orders, and the accents Czech names are typed without. */
@OptIn(ExperimentalCoroutinesApi::class)
class ContactsProviderTest {
    private val permission = FakeContactsPermission(granted = true)
    private val contacts = FakeContactSource(
        contact("Šimon Novák", familyFirst = "Novák Šimon", number = "777 123 456", key = "simon"),
        contact("Petr Novák", familyFirst = "Novák Petr", number = "777 654 321", key = "petr"),
    )

    private fun TestScope.provider(
        source: ContactSource = contacts,
        contactsOn: Flow<Boolean> = flowOf(true),
    ) = ContactsProvider(
        permission,
        source,
        EntryProviderFactory(InMemoryUsageStore(), withTransliteration, Dispatchers.Unconfined),
        backgroundScope,
        contactsOn,
    )

    @Test
    fun `without the permission no contact is read and none is found`() = runTest {
        permission.state.value = false

        assertTrue(provider().rows("sim").isEmpty())
        assertEquals(0, contacts.reads)
    }

    @Test
    fun `without the permission the contacts changes flow is never collected`() = runTest {
        permission.state.value = false

        assertTrue(provider().rows("sim").isEmpty())
        runCurrent()

        assertEquals(0, contacts.changesStarted)
        assertEquals(0, contacts.reads)
    }

    @Test
    fun `without the permission a source that throws SecurityException when opened does not crash search`() = runTest {
        permission.state.value = false
        val denied = DeniedContactSource()

        assertTrue(provider(denied).rows("sim").isEmpty())
        runCurrent()

        assertEquals(0, denied.changesCollections)
        assertEquals(0, denied.reads)
    }

    @Test
    fun `a prefix typed without accents finds a Czech name`() = runTest {
        val provider = provider()

        assertEquals(listOf("Šimon Novák"), provider.titles("sim"))
        assertEquals(listOf("Šimon Novák"), provider.titles("SIMONN"))
    }

    @Test
    fun `contacts turned off are not read`() = runTest {
        val provider = provider(contactsOn = MutableStateFlow(false))

        assertTrue(provider.rows("sim").isEmpty())
        runCurrent()

        assertEquals(0, contacts.reads)
        assertEquals(0, contacts.changesStarted)
    }

    @Test
    fun `the family-first order finds a contact by surname`() = runTest {
        assertEquals(listOf("Petr Novák", "Šimon Novák"), provider().titles("novak"))
    }

    @Test
    fun `an exact match ranks before the contacts that only start with the text`() = runTest {
        contacts.records += contact("Novak", familyFirst = null, number = null, key = "novak")

        assertEquals(listOf("Novak", "Petr Novák", "Šimon Novák"), provider().titles("novak"))
    }

    @Test
    fun `a row carries the number to show, the URI to open, photo ref and the contact's usage key`() = runTest {
        contacts.records[0] = ContactRecord(
            lookupUri = "content://com.android.contacts/contacts/lookup/simon/1",
            name = "Šimon Novák",
            familyFirst = "Novák Šimon",
            number = "777 123 456",
            lookupKey = "simon",
            photoUri = "content://com.android.contacts/contacts/1/photo",
            photoId = "42",
        )
        val row = provider().rows("sim").single()

        assertEquals("content://com.android.contacts/contacts/lookup/simon/1", row.entry.id)
        assertEquals("777 123 456", row.entry.subtitle)
        assertEquals("content://com.android.contacts/contacts/1/photo", row.entry.photoUri)
        assertEquals("42", row.entry.photoId)
        assertEquals(UsageKind.Contact, row.entry.usageKey?.kind)
        assertEquals("simon", row.entry.usageKey?.id)
    }

    @Test
    fun `the contacts are read once and again only when they change`() = runTest {
        val provider = provider()
        provider.titles("sim")
        provider.titles("petr")
        assertEquals(1, contacts.reads)

        contacts.records += contact("Šárka Malá", familyFirst = null, number = null, key = "sarka")
        contacts.notifyChange()
        runCurrent()

        assertEquals(listOf("Šárka Malá"), provider.titles("sark"))
        assertEquals(2, contacts.reads)
    }

    @Test
    fun `a permission granted after the first run starts finding contacts`() = runTest {
        val provider = provider()
        permission.state.value = false
        assertTrue(provider.rows("sim").isEmpty())

        permission.state.value = true
        runCurrent()

        assertEquals(listOf("Šimon Novák"), provider.titles("sim"))
    }

    @Test
    fun `a permission granted while search is active subscribes to changes and follows live updates`() = runTest {
        val provider = provider()
        permission.state.value = false
        assertTrue(provider.rows("sim").isEmpty())
        assertEquals(0, contacts.changesStarted)

        permission.state.value = true
        runCurrent()

        assertEquals(listOf("Šimon Novák"), provider.titles("sim"))
        assertTrue("changes should be subscribed after the grant", contacts.changesStarted > 0)
        val readsAfterGrant = contacts.reads

        contacts.records += contact("Šárka Malá", familyFirst = null, number = null, key = "sarka")
        contacts.notifyChange()
        runCurrent()

        assertEquals(listOf("Šárka Malá"), provider.titles("sark"))
        assertTrue(contacts.reads > readsAfterGrant)
    }

    private fun contact(name: String, familyFirst: String?, number: String?, key: String) = ContactRecord(
        lookupUri = "content://com.android.contacts/contacts/lookup/$key/1",
        name = name,
        familyFirst = familyFirst,
        number = number,
        lookupKey = key,
    )
}

private suspend fun SearchProvider.rows(text: String): List<EntryResult> =
    search(SearchQuery(text, withTransliteration)).first().map { it as EntryResult }

private suspend fun SearchProvider.titles(text: String): List<String> = rows(text).map { it.entry.title }

private class FakeContactsPermission(granted: Boolean) : ContactsPermission {
    val state = MutableStateFlow(granted)

    override val granted: MutableStateFlow<Boolean> = state

    override fun refresh() = Unit
}

/** A source whose read count a test can check, so that "read once" is provable. */
private class FakeContactSource(vararg initial: ContactRecord) : ContactSource {
    val records = initial.toMutableList()
    private val versions = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    var reads = 0
        private set
    var changesStarted = 0
        private set

    override val changes: Flow<Unit> = versions.onStart { changesStarted++ }

    override fun read(): List<ContactRecord> {
        reads++
        return records.toList()
    }

    fun notifyChange() {
        versions.tryEmit(Unit)
    }
}

/** Mirrors the device: opening the contacts provider without `READ_CONTACTS` throws `SecurityException`. */
private class DeniedContactSource : ContactSource {
    var reads = 0
        private set
    var changesCollections = 0
        private set

    override val changes: Flow<Unit> = flow {
        changesCollections++
        throw SecurityException(
            "Permission Denial: opening provider com.android.providers.contacts.ContactsProvider2 " +
                "requires android.permission.READ_CONTACTS",
        )
    }

    override fun read(): List<ContactRecord> {
        reads++
        throw SecurityException(
            "Permission Denial: opening provider com.android.providers.contacts.ContactsProvider2 " +
                "requires android.permission.READ_CONTACTS",
        )
    }
}
