package dev.sebesta.dastlauncher.data.search.provider

import dev.sebesta.dastlauncher.data.search.ContactsPermission
import dev.sebesta.dastlauncher.data.search.SearchEntry
import dev.sebesta.dastlauncher.data.search.SearchProvider
import dev.sebesta.dastlauncher.data.search.SearchQuery
import dev.sebesta.dastlauncher.data.search.SearchResult
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.contacts.ContactSource
import dev.sebesta.dastlauncher.data.search.contacts.toSearchEntries
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart

/**
 * Contacts found by name. Nothing is read without `READ_CONTACTS`, and the rows are dropped the moment the user takes
 * the permission away (rule 68). Names are read once and again only when the contacts or the permission change
 * (rule 71).
 */
internal class ContactsProvider(
    private val permission: ContactsPermission,
    contacts: ContactSource,
    factory: EntryProviderFactory,
    scope: CoroutineScope,
) : SearchProvider {
    override val source = SearchSource.Contacts

    private val entries: Flow<List<SearchEntry>> = combine(
        contacts.changes.onStart { emit(Unit) },
        permission.granted,
    ) { _, granted -> if (granted) contacts.read().toSearchEntries() else emptyList() }
        .shareWhileSearching(scope)

    private val delegate: SearchProvider = factory.create(SearchSource.Contacts, entries)

    override fun search(query: SearchQuery): Flow<List<SearchResult>> = delegate.search(query)
}
