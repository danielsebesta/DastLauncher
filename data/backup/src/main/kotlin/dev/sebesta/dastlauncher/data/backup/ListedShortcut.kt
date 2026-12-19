package dev.sebesta.dastlauncher.data.backup

data class ListedShortcut(
    val packageName: String,
    val shortcutId: String,
    val profileKind: ProfileKind,
    val favouriteOrder: Int? = null,
    val folder: ListedShortcutFolder? = null,
    val customLabel: String? = null,
)

data class ListedShortcutFolder(
    val name: String,
    val order: Int,
    val memberOrder: Int,
)

data class ShortcutReference(
    val packageName: String,
    val shortcutId: String,
    val profileKind: ProfileKind,
)

internal fun ListedShortcut.reference(): ShortcutReference =
    ShortcutReference(packageName, shortcutId, profileKind)
