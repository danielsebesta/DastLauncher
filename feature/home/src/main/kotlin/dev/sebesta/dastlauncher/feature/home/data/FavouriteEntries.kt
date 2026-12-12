package dev.sebesta.dastlauncher.feature.home.data

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.data.apps.hasLibraryKey
import dev.sebesta.dastlauncher.data.apps.storedProfile
import dev.sebesta.dastlauncher.data.library.AppKey
import dev.sebesta.dastlauncher.data.library.FavouriteItem

/**
 * Favourite rows as entries, in the user's order.
 *
 * A row whose app is gone is a tombstone: it is kept in the store for 30 days but shows nothing, so it is left out
 * here (app index rules 13 and 14). An update that renamed a package's only launcher activity keeps its row, because
 * the row is then matched by package (rule 15).
 */
internal fun AppIndex.favouriteEntries(rows: List<FavouriteItem>): List<AppEntry> = rows.mapNotNull { row ->
    val key = (row as? FavouriteItem.App)?.key ?: return@mapNotNull null
    entries.firstOrNull { it.hasLibraryKey(key) } ?: renamedEntryOf(key)
}

/** The one entry of the package in that profile, when an update replaced the activity the row was stored with. */
private fun AppIndex.renamedEntryOf(key: AppKey): AppEntry? {
    val serial = profiles.firstOrNull { it.kind.storedProfile() == key.profile }?.serial ?: return null
    return entriesOf(key.packageName, serial).singleOrNull()
}
