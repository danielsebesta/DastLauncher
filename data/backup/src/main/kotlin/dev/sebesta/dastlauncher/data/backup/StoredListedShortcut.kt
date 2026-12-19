package dev.sebesta.dastlauncher.data.backup

data class StoredListedShortcut(
    val packageName: String,
    val shortcutId: String,
    val profile: StoredProfile,
    val favouriteOrder: Int? = null,
    val folder: StoredListedShortcutFolder? = null,
    val customLabel: String? = null,
)

data class StoredListedShortcutFolder(
    val name: String,
    val order: Int,
    val memberOrder: Int,
)
