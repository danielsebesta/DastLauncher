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

internal fun AppIndex.favouriteItems(
    rows: List<FavouriteItem>,
    folders: List<Folder>,
    shortcuts: Map<ShortcutKey, HomeShortcut>,
): List<HomeFavourite> = favouriteRows(rows, folders, shortcuts).map { it.first }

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

internal fun AppIndex.folderApps(folder: Folder): List<AppEntry> =
    folder.members.mapNotNull { member -> (member as? FolderMember.App)?.let { entryFor(it.key) } }

internal fun AppIndex.folderMembers(
    folder: Folder,
    shortcuts: Map<ShortcutKey, HomeShortcut>,
): List<HomeFolderMember> = folder.members.mapNotNull { member ->
    when (member) {
        is FolderMember.App -> entryFor(member.key)?.let(HomeFolderMember::App)
        is FolderMember.Shortcut -> shortcuts[member.key]?.let(HomeFolderMember::Shortcut)
    }
}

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

private fun AppIndex.renamedEntryOf(key: AppKey): AppEntry? {
    val serial = profiles.firstOrNull { it.kind.storedProfile() == key.profile }?.serial ?: return null
    return entriesOf(key.packageName, serial).singleOrNull()
}
