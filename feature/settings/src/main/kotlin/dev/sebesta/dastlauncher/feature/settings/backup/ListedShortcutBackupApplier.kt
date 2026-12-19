package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.data.backup.ListedShortcut
import dev.sebesta.dastlauncher.data.library.FavouriteItem
import dev.sebesta.dastlauncher.data.library.Folder
import dev.sebesta.dastlauncher.data.library.FolderMember
import dev.sebesta.dastlauncher.data.library.LibraryStore
import dev.sebesta.dastlauncher.data.library.LibraryTarget
import dev.sebesta.dastlauncher.data.library.ShortcutKey
import kotlinx.coroutines.flow.first
import dev.sebesta.dastlauncher.data.backup.ProfileKind as BackupProfileKind
import dev.sebesta.dastlauncher.data.library.ProfileKind as LibraryProfileKind

/**
 * Writes the listed-shortcuts section of a confirmed import plan. The section owns the registry and
 * the placements only it can name, so applying it is a replacement, not a merge:
 *
 * - a shortcut listed on this phone but not in the file is removed from the list, with its favourite
 *   row, folder membership and label, exactly as "Remove from list" does;
 * - the registry becomes the file's, in one store write;
 * - each record's favourite row, folder membership and custom label are put where the file says, or
 *   taken away where the file says there is none. A folder the file names and this phone does not
 *   have (a folder of shortcuts alone has no app section to create it) is created at its place.
 *
 * It runs after the favourites, folders and renames sections, whose clear-then-add writes would
 * otherwise take the shortcut placements with them. Afterwards the complete pinned set of every
 * touched package is reported to the platform (app-popup rule 51): a restored PWA is only pinned on
 * this phone once the platform is told, and a removed one only unpinned the same way. The report is
 * the stored set after the writes, never a delta.
 *
 * A write the store refuses fails the section like a thrown error, so the caller's rollback sees it.
 */
internal class ListedShortcutBackupApplier(
    private val library: LibraryStore,
    private val reportPinned: suspend (key: ShortcutKey, pinnedIds: Set<String>) -> Unit,
) {
    suspend fun apply(records: List<ListedShortcut>) {
        val before = library.listedShortcuts.first()
        val keys = records.map { it.toKey() }
        for (removed in before.filterNot { it in keys }) {
            requireWritten(library.removeListedShortcut(removed))
        }
        requireWritten(library.replaceListedShortcuts(keys))
        reconcileFolders(records)
        reconcileFavourites(records)
        for (record in records) {
            requireWritten(library.rename(LibraryTarget.Shortcut(record.toKey()), record.customLabel.orEmpty()))
        }
        reportTouched(before + keys)
    }

    private suspend fun reconcileFolders(records: List<ListedShortcut>) {
        for (record in records.filter { it.folder == null }) {
            removeFromFolder(record.toKey())
        }
        val claimed = mutableSetOf<Long>()
        val placed = records.filter { it.folder != null }
            .sortedWith(compareBy({ it.folder?.order }, { it.folder?.memberOrder }))
        for (record in placed) {
            val folder = checkNotNull(record.folder)
            val target = LibraryTarget.Shortcut(record.toKey())
            val existing = findFolder(folder.name, folder.order, claimed)
            val folderId = if (existing != null) {
                claimed += existing.id
                if (existing.members.none { it is FolderMember.Shortcut && it.key == record.toKey() }) {
                    requireWritten(library.addFolderMember(existing.id, target))
                }
                existing.id
            } else {
                val created = library.createFolder(folder.name, target)
                    ?: throw IllegalStateException(WRITE_REFUSED)
                claimed += created
                moveFolderRow(created, folder.order)
                created
            }
            moveMember(folderId, target, folder.memberOrder)
        }
    }

    /**
     * The folder a record names: name and favourite position together, as the folders section names
     * it. Positions shift when the favourites section pruned a row, so a lone folder of that name is
     * still the folder; with several, the first one this apply has not already claimed.
     */
    private suspend fun findFolder(name: String, order: Int, claimed: Set<Long>): Folder? {
        val folders = library.folders.first()
        val favourites = library.favourites.first()
        val named = folders.filter { it.name == name }
        return named.firstOrNull { folder ->
            favourites.indexOfFirst { it is FavouriteItem.Folder && it.id == folder.id } == order
        } ?: named.firstOrNull { it.id !in claimed }
            ?: named.firstOrNull()
    }

    private suspend fun removeFromFolder(key: ShortcutKey) {
        val folder = library.folders.first().firstOrNull { candidate ->
            candidate.members.any { it is FolderMember.Shortcut && it.key == key }
        } ?: return
        requireWritten(library.removeFolderMember(folder.id, LibraryTarget.Shortcut(key)))
    }

    private suspend fun moveFolderRow(folderId: Long, order: Int) {
        val favourites = library.favourites.first()
        val from = favourites.indexOfFirst { it is FavouriteItem.Folder && it.id == folderId }
        if (from >= 0) {
            requireWritten(library.moveFavourite(favourites[from], favourites[order.coerceIn(0, favourites.lastIndex)]))
        }
    }

    private suspend fun moveMember(folderId: Long, target: LibraryTarget.Shortcut, memberOrder: Int) {
        val folder = library.folders.first().firstOrNull { it.id == folderId } ?: return
        val from = folder.members.indexOfFirst { it is FolderMember.Shortcut && it.key == target.key }
        if (from >= 0 && folder.members.isNotEmpty()) {
            val to = memberOrder.coerceIn(0, folder.members.lastIndex)
            requireWritten(library.moveFolderMember(folderId, target, to))
        }
    }

    private suspend fun reconcileFavourites(records: List<ListedShortcut>) {
        for (record in records.filter { it.favouriteOrder == null }) {
            val target = LibraryTarget.Shortcut(record.toKey())
            if (library.favourites.first().any { it is FavouriteItem.Shortcut && it.key == record.toKey() }) {
                // Listed by now, so this takes the row alone and leaves list, folder and label.
                requireWritten(library.removeFavourite(target))
            }
        }
        val placed = records.filter { it.favouriteOrder != null }.sortedBy { it.favouriteOrder }
        for (record in placed) {
            val target = LibraryTarget.Shortcut(record.toKey())
            if (library.favourites.first().none { it is FavouriteItem.Shortcut && it.key == record.toKey() }) {
                requireWritten(library.addFavourite(target))
            }
            val favourites = library.favourites.first()
            val from = favourites.indexOfFirst { it is FavouriteItem.Shortcut && it.key == record.toKey() }
            val to = checkNotNull(record.favouriteOrder).coerceIn(0, favourites.lastIndex)
            if (from >= 0) requireWritten(library.moveFavourite(favourites[from], favourites[to]))
        }
    }

    /** The complete stored pinned set of each touched package and profile, after every write. */
    private suspend fun reportTouched(touched: List<ShortcutKey>) {
        val favourites = library.favourites.first()
        val folders = library.folders.first()
        val listed = library.listedShortcuts.first()
        val stored = buildList {
            favourites.forEach { if (it is FavouriteItem.Shortcut) add(it.key) }
            folders.forEach { folder ->
                folder.members.forEach { if (it is FolderMember.Shortcut) add(it.key) }
            }
            addAll(listed)
        }
        val representatives = touched.distinctBy { it.packageName to it.profile }
        for (key in representatives) {
            val pinned = stored
                .filter { it.packageName == key.packageName && it.profile == key.profile }
                .map { it.shortcutId }
                .toSet()
            reportPinned(key, pinned)
        }
    }
}

private fun ListedShortcut.toKey(): ShortcutKey = ShortcutKey(
    packageName = packageName,
    shortcutId = shortcutId,
    profile = when (profileKind) {
        BackupProfileKind.PERSONAL -> LibraryProfileKind.Personal
        BackupProfileKind.WORK -> LibraryProfileKind.Work
    },
)

private fun requireWritten(written: Boolean) {
    if (!written) throw IllegalStateException(WRITE_REFUSED)
}

private const val WRITE_REFUSED: String = "A library write was refused while restoring a backup"
