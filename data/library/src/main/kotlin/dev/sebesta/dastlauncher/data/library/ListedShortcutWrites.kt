package dev.sebesta.dastlauncher.data.library

import androidx.room3.withWriteTransaction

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

internal suspend fun LibraryDatabase.removeListedShortcut(key: ShortcutKey): Boolean {
    val identity = key.identity() ?: return false
    return withWriteTransaction {
        val listed = listedShortcutDao().delete(identity) > 0
        val unpinned = removePinnedShortcut(identity)
        listed || unpinned
    }
}

internal suspend fun LibraryDatabase.replaceListedShortcuts(keys: List<ShortcutKey>): Boolean {
    val rows = keys.distinct().map { key ->
        val identity = key.identity() ?: return false
        key.toListedEntity(identity)
    }
    return withWriteTransaction {
        listedShortcutDao().deleteAll()
        rows.forEach { row -> listedShortcutDao().insert(row) }
        true
    }
}
