package dev.sebesta.dastlauncher.data.search.contacts

import dev.sebesta.dastlauncher.data.search.SearchEntry
import dev.sebesta.dastlauncher.data.search.SearchField
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.match.FieldRole
import dev.sebesta.dastlauncher.data.usage.UsageKey
import dev.sebesta.dastlauncher.data.usage.UsageKind

/**
 * Contacts as search entries. The family-first order is another reading of the same name, so a match on it ranks
 * like a match on the shown name (rules 2.2 and 2.4), and the id is the lookup URI the row opens.
 */
internal fun List<ContactRecord>.toSearchEntries(): List<SearchEntry> = map { it.toSearchEntry() }

private fun ContactRecord.toSearchEntry() = SearchEntry(
    source = SearchSource.Contacts,
    id = lookupUri,
    title = name,
    fields = listOfNotNull(familyFirst?.let { SearchField(it, FieldRole.Shown) }),
    subtitle = number,
    usageKey = UsageKey(UsageKind.Contact, lookupKey),
    photoUri = photoUri,
    photoId = photoId,
)
