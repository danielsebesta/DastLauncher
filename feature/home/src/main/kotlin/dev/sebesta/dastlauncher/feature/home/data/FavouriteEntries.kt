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
import dev.sebesta.dastlauncher.data.library.ShortcutKey
import dev.sebesta.dastlauncher.feature.home.HomeFavourite
import dev.sebesta.dastlauncher.feature.home.HomeFolderMember
import dev.sebesta.dastlauncher.feature.home.HomeShortcut

/**
 * Favourite rows as home shows them, in the user's order: apps, pinned and listed shortcuts, and folders
 * with their members resolved.
 *
 * A row whose app is gone is a tombstone: it is kept in the store for 30 days but shows nothing, so it is
 * left out here (app index rules 13 and 14); a folder left with nothing to show goes the same way and
 * stays stored (folders spec rule 5). A shortcut whose owning package is gone is a tombstone the same way
 * and is absent from [shortcuts]; a folder holding only that shortcut therefore hides, while a folder
 * holding only a live shortcut shows. An update that renamed a package's only launcher activity keeps its
 * app row, because the row is then matched by package (rule 15).
 *
 * [shortcuts] holds every stored shortcut that has a row (see `homeShortcuts`); a favourite or folder
 * member missing from it is a tombstone, never a row with a guessed name.
 */
internal fun AppIndex.favouriteItems(
    rows: List<FavouriteItem>,
    folders: List<Folder>,
    shortcuts: Map<ShortcutKey, HomeShortcut>,
): List<HomeFavourite> = favouriteRows(rows, folders, shortcuts).map { it.first }

/**
 * Each favourite home shows beside the stored row it came from, in order. Two stored rows that now name the
 * same entry, one stored before an update renamed the activity, show once: home's rows need unique keys.
 */
internal fun AppIndex.favouriteRows(
    rows: List<FavouriteItem>,
    folders: List<Folder>,
    shortcuts: Map<ShortcutKey, HomeShortcut>,
): List<Pair<HomeFavourite, FavouriteItem>> {
    val foldersById = folders.associateBy { it.id }
    return rows.mapNotNull { row ->
        val favourite = when (row) {
            is FavouriteItem.App -> entryFor(row.key)?.let(HomeFavourite::App)
            is FavouriteItem.Folder -> foldersById[row.id]?.let { folderRow(it, shortcuts) }
            is FavouriteItem.Shortcut -> shortcuts[row.key]?.let(HomeFavourite::Shortcut)
        }
        favourite?.let { it to row }
    }.distinctBy { (favourite, _) ->
        when (favourite) {
            is HomeFavourite.App -> favourite.entry.id
            is HomeFavourite.Folder -> favourite.id
            is HomeFavourite.Shortcut -> favourite.shortcut.stableKey
        }
    }
}

/** The folder's apps the index still has, in the folder's order. */
internal fun AppIndex.folderApps(folder: Folder): List<AppEntry> =
    folder.members.mapNotNull { member -> (member as? FolderMember.App)?.let { entryFor(it.key) } }

/** The folder's members the index and the resolver still have, in the folder's order. */
internal fun AppIndex.folderMembers(
    folder: Folder,
    shortcuts: Map<ShortcutKey, HomeShortcut>,
): List<HomeFolderMember> = folder.members.mapNotNull { member ->
    when (member) {
        is FolderMember.App -> entryFor(member.key)?.let(HomeFolderMember::App)
        is FolderMember.Shortcut -> shortcuts[member.key]?.let(HomeFolderMember::Shortcut)
    }
}

/**
 * The shortcut ids of [app]'s package and profile that favourites, a folder or the alphabetical list pin
 * — what the sheet's pin buttons and the platform's pinned report are built from (app-popup rules 14
 * and 51). The listed union is PR1's; it stays here so every caller reports the same complete set.
 */
internal fun pinnedShortcutIds(
    app: AppEntry,
    rows: List<FavouriteItem>,
    folders: List<Folder>,
    listed: Collection<ShortcutKey> = emptyList(),
): Set<String> {
    if (app.profileKind == ProfileKind.Private) return emptySet()
    val keys = rows.filterIsInstance<FavouriteItem.Shortcut>().map { it.key } +
        folders.flatMap { it.members }.filterIsInstance<FolderMember.Shortcut>().map { it.key } +
        listed
    return pinnedIdsIn(keys, app.id.packageName, app.profileKind.storedProfile())
}

private fun AppIndex.folderRow(
    folder: Folder,
    shortcuts: Map<ShortcutKey, HomeShortcut>,
): HomeFavourite.Folder? =
    folderMembers(folder, shortcuts).takeIf { it.isNotEmpty() }
        ?.let { HomeFavourite.Folder(folder.id, folder.name, it) }

private fun AppIndex.entryFor(key: AppKey): AppEntry? =
    entries.firstOrNull { it.hasLibraryKey(key) } ?: renamedEntryOf(key)

/** The one entry of the package in that profile, when an update replaced the activity the row was stored with. */
private fun AppIndex.renamedEntryOf(key: AppKey): AppEntry? {
    val serial = profiles.firstOrNull { it.kind.storedProfile() == key.profile }?.serial ?: return null
    return entriesOf(key.packageName, serial).singleOrNull()
}
