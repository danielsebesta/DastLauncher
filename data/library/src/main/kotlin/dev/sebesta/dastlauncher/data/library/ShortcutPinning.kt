package dev.sebesta.dastlauncher.data.library

internal suspend fun LibraryDatabase.isShortcutPinned(identity: String): Boolean {
    if (listedShortcutDao().list().any { it.identity == identity }) return true
    if (favouriteDao().list().any { it.identity == identity }) return true
    return folderDao().listMembers().any { it.identity == identity }
}

internal suspend fun LibraryDatabase.deleteShortcutLabelIfUnpinned(identity: String) {
    if (!isShortcutPinned(identity)) customisationDao().deleteLabel(identity)
}
