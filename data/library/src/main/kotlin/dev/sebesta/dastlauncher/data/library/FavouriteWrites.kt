package dev.sebesta.dastlauncher.data.library

import androidx.room3.withWriteTransaction

internal suspend fun LibraryDatabase.addFavourite(target: LibraryTarget): Boolean {
    val identity = target.identity() ?: return false
    return withWriteTransaction {
        val slots = favouriteDao().list()
        if (slots.any { it.identity == identity }) {
            false
        } else {
            favouriteDao().insert(target.toSlot(position = slots.size, identity = identity))
            true
        }
    }
}

internal suspend fun LibraryDatabase.removeFavourite(target: LibraryTarget): Boolean {
    val identity = target.identity() ?: return false
    return withWriteTransaction {
        when (target) {
            is LibraryTarget.App -> removeAppFavourite(identity)

            is LibraryTarget.Shortcut ->
                if (listedShortcutDao().list().any { it.identity == identity }) {
                    removeAppFavourite(identity)
                } else {
                    removePinnedShortcut(identity)
                }
        }
    }
}

/**
 * Puts [moved] where [anchor] stands. Rows are named, not counted: home leaves out the rows it cannot show
 * (a locked profile, a shortcut not loaded yet), so a position on screen is not a position in this table.
 */
internal suspend fun LibraryDatabase.moveFavourite(moved: FavouriteItem, anchor: FavouriteItem): Boolean =
    withWriteTransaction {
        val slots = favouriteDao().list()
        val fromIndex = slots.indexOfFirst { it.toItem() == moved }
        val toIndex = slots.indexOfFirst { it.toItem() == anchor }
        if (fromIndex < 0 || toIndex < 0) {
            false
        } else {
            if (fromIndex != toIndex) {
                val reordered = slots.toMutableList()
                reordered.add(toIndex, reordered.removeAt(fromIndex))
                favouriteDao().rewrite(reordered)
            }
            true
        }
    }

internal suspend fun FavouriteDao.rewrite(slots: List<FavouriteSlotEntity>) {
    deleteAll()
    if (slots.isEmpty()) return
    insertAll(slots.mapIndexed { index, slot -> slot.copy(position = index) })
}

private suspend fun LibraryDatabase.removeAppFavourite(identity: String): Boolean {
    val slots = favouriteDao().list()
    if (slots.none { it.identity == identity }) return false
    favouriteDao().rewrite(slots.filter { it.identity != identity })
    return true
}

internal suspend fun LibraryDatabase.removePinnedShortcut(identity: String): Boolean {
    val slots = favouriteDao().list()
    val folderIds = folderDao().listMembers().filter { it.identity == identity }.map { it.folderId }.distinct()
    if (slots.none { it.identity == identity } && folderIds.isEmpty()) return false
    folderDao().deleteMembersByIdentity(identity)
    val emptied = folderIds.filter { folderId -> membersOf(folderId).isEmpty() }
    emptied.forEach { folderId -> folderDao().deleteFolder(folderId) }
    val removed = emptied.toSet()
    favouriteDao().rewrite(slots.filter { it.identity != identity && it.folderId !in removed })
    folderIds.filter { it !in removed }.forEach { folderId -> rewriteMembers(folderId, membersOf(folderId)) }
    customisationDao().deleteLabel(identity)
    return true
}
