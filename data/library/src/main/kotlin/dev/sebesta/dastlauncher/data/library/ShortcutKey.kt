package dev.sebesta.dastlauncher.data.library

data class ShortcutKey(
    val packageName: String,
    val shortcutId: String,
    val profile: ProfileKind,
) {
    val stableId: String
        get() = "shortcut:$profile:${packageName.length}:$packageName:${shortcutId.length}:$shortcutId"
}
