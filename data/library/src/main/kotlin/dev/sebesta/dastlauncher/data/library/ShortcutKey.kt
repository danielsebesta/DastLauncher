package dev.sebesta.dastlauncher.data.library

data class ShortcutKey(
    val packageName: String,
    val shortcutId: String,
    val profile: ProfileKind,
)
