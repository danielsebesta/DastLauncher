package dev.sebesta.dastlauncher.data.backup

/**
 * A listed shortcut as storage holds it, before the exporter decides what may be written. A private
 * record is dropped rather than written as personal, exactly like a private app entry: nothing about
 * Private Space is ever exported, even if a bug stored it.
 */
data class StoredListedShortcut(
    val packageName: String,
    val shortcutId: String,
    val profile: StoredProfile,
    val favouriteOrder: Int? = null,
    val folder: StoredListedShortcutFolder? = null,
    val customLabel: String? = null,
)

/** The folder a stored listed shortcut belongs to; see [ListedShortcutFolder] for the positions. */
data class StoredListedShortcutFolder(
    val name: String,
    val order: Int,
    val memberOrder: Int,
)
