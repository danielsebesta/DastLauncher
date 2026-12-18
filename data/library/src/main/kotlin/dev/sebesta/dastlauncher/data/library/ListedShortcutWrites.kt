package dev.sebesta.dastlauncher.data.library

import androidx.room3.withWriteTransaction

/** Lists [key] and appends it to favourites in one transaction, so an accepted pin request is never half stored. */
internal suspend fun LibraryDatabase.addListedShortcutFavourite(key: ShortcutKey): Boolean {
    val identity = key.identity() ?: return false
    return withWriteTransaction {
        listedShortcutDao().insert(key.toListedEntity(identity))
        val slots = favouriteDao().list()
        if (slots.none { it.identity == identity }) {
            favouriteDao().insert(LibraryTarget.Shortcut(key).toSlot(position = slots.size, identity = identity))
        }
        true
    }
}

/** Removes [key] from the list, favourites and every folder, with its custom label. */
internal suspend fun LibraryDatabase.removeListedShortcut(key: ShortcutKey): Boolean {
    val identity = key.identity() ?: return false
    return withWriteTransaction {
        val listed = listedShortcutDao().delete(identity) > 0
        val unpinned = removePinnedShortcut(identity)
        listed || unpinned
    }
}
