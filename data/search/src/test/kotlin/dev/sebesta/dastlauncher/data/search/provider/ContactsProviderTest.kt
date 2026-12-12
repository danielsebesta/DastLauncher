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
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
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

    private fun TestScope.provider() = ContactsProvider(
        permission,
        contacts,
        EntryProviderFactory(InMemoryUsageStore(), withTransliteration),
        backgroundScope,
    )

    @Test
    fun `without the permission no contact is read and none is found`() = runTest {
        permission.state.value = false

        assertTrue(provider().rows("sim").isEmpty())
        assertEquals(0, contacts.reads)
    }

    @Test
    fun `a prefix typed without accents finds a Czech name`() = runTest {
        val provider = provider()

        assertEquals(listOf("Šimon Novák"), provider.titles("sim"))
        assertEquals(listOf("Šimon Novák"), provider.titles("SIMONN"))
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
    fun `a row carries the number to show, the URI to open and the contact's usage key`() = runTest {
        val row = provider().rows("sim").single()

        assertEquals("content://com.android.contacts/contacts/lookup/simon/1", row.entry.id)
        assertEquals("777 123 456", row.entry.subtitle)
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

    override val changes: Flow<Unit> = versions

    override fun read(): List<ContactRecord> {
        reads++
        return records.toList()
    }

    fun notifyChange() {
        versions.tryEmit(Unit)
    }
}
