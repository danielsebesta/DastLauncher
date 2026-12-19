package dev.sebesta.dastlauncher.data.search.contacts

import dev.sebesta.dastlauncher.data.search.SearchEntry
import dev.sebesta.dastlauncher.data.search.SearchField
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.match.FieldRole
import dev.sebesta.dastlauncher.data.usage.UsageKey
import dev.sebesta.dastlauncher.data.usage.UsageKind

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
