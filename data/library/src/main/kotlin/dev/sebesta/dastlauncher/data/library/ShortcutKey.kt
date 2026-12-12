package dev.sebesta.dastlauncher.data.library

/** A pinned shortcut. The shortcut id is the one the app published, not a row id of ours. */
data class ShortcutKey(
    val packageName: String,
    val shortcutId: String,
    val profile: ProfileKind,
)
