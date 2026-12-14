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
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart

/**
 * Contacts found by name. Nothing is read without `READ_CONTACTS`, and the rows are dropped the moment the user takes
 * the permission away (rule 68). Names are read once and again only when the contacts or the permission change
 * (rule 71).
 *
 * The contacts flow is only subscribed to while the permission is granted: merely opening the contacts provider
 * without it throws `SecurityException`, so collecting [ContactSource.changes] eagerly (as a `combine` would) crashes
 * search on a phone that never granted access. Granting the permission at runtime while search is active starts
 * observing live contact updates automatically.
 */
internal class ContactsProvider(
    private val permission: ContactsPermission,
    private val contacts: ContactSource,
    factory: EntryProviderFactory,
    scope: CoroutineScope,
    contactsOn: Flow<Boolean> = flowOf(true),
) : SearchProvider {
    override val source = SearchSource.Contacts

    @OptIn(ExperimentalCoroutinesApi::class)
    private val entries: Flow<List<SearchEntry>> = contactsOn.flatMapLatest { enabled ->
        if (!enabled) {
            flowOf(emptyList())
        } else {
            permission.granted.flatMapLatest { granted ->
                if (granted) {
                    contacts.changes.onStart { emit(Unit) }.map { contacts.read().toSearchEntries() }
                } else {
                    flowOf(emptyList())
                }
            }
        }
    }.shareWhileSearching(scope)

    private val delegate: SearchProvider = factory.create(SearchSource.Contacts, entries)

    override fun search(query: SearchQuery): Flow<List<SearchResult>> = delegate.search(query)
}
