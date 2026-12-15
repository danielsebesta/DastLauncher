package dev.sebesta.dastlauncher.feature.home.data

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.apps.hasLibraryKey
import dev.sebesta.dastlauncher.data.apps.storedProfile
import dev.sebesta.dastlauncher.data.library.AppKey
import dev.sebesta.dastlauncher.data.library.FavouriteItem
import dev.sebesta.dastlauncher.data.library.Folder
import dev.sebesta.dastlauncher.data.library.FolderMember
import dev.sebesta.dastlauncher.feature.home.HomeFavourite

/**
 * Favourite rows as home shows them, in the user's order: apps, and folders with their apps resolved.
 *
 * A row whose app is gone is a tombstone: it is kept in the store for 30 days but shows nothing, so it is left out
 * here (app index rules 13 and 14); a folder left with no app to show goes the same way and stays stored (folders
 * spec rule 5). An update that renamed a package's only launcher activity keeps its row, because the row is then
 * matched by package (rule 15).
 */
internal fun AppIndex.favouriteItems(rows: List<FavouriteItem>, folders: List<Folder>): List<HomeFavourite> {
    val foldersById = folders.associateBy { it.id }
    return rows.mapNotNull { row ->
        when (row) {
            is FavouriteItem.App -> entryFor(row.key)?.let(HomeFavourite::App)
            is FavouriteItem.Folder -> foldersById[row.id]?.let(::folderRow)
            is FavouriteItem.Shortcut -> null
        }
    }
}

/** The folder's apps the index still has, in the folder's order. Pinned shortcuts are not home rows yet. */
internal fun AppIndex.folderApps(folder: Folder): List<AppEntry> =
    folder.members.mapNotNull { member -> (member as? FolderMember.App)?.let { entryFor(it.key) } }

/**
 * The shortcut ids of [app]'s package and profile that favourites or a folder pin — what the sheet's pin
 * buttons and the platform's pinned report are built from (app-popup rules 14 and 51).
 */
internal fun pinnedShortcutIds(app: AppEntry, rows: List<FavouriteItem>, folders: List<Folder>): Set<String> {
    if (app.profileKind == ProfileKind.Private) return emptySet()
    val keys = rows.filterIsInstance<FavouriteItem.Shortcut>().map { it.key } +
        folders.flatMap { it.members }.filterIsInstance<FolderMember.Shortcut>().map { it.key }
    return pinnedIdsIn(keys, app.id.packageName, app.profileKind.storedProfile())
}

private fun AppIndex.folderRow(folder: Folder): HomeFavourite.Folder? =
    folderApps(folder).takeIf { it.isNotEmpty() }?.let { HomeFavourite.Folder(folder.id, folder.name, it) }

private fun AppIndex.entryFor(key: AppKey): AppEntry? =
    entries.firstOrNull { it.hasLibraryKey(key) } ?: renamedEntryOf(key)

/** The one entry of the package in that profile, when an update replaced the activity the row was stored with. */
private fun AppIndex.renamedEntryOf(key: AppKey): AppEntry? {
    val serial = profiles.firstOrNull { it.kind.storedProfile() == key.profile }?.serial ?: return null
    return entriesOf(key.packageName, serial).singleOrNull()
}
