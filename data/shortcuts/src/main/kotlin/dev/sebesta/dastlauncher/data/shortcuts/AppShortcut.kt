package dev.sebesta.dastlauncher.data.shortcuts

data class AppShortcut(
    val id: String,
    val shortLabel: String,
    val longLabel: String,
    val rank: Int,
    val isManifest: Boolean,
    val isDynamic: Boolean,
    val isEnabled: Boolean,
    val isPinned: Boolean,
    val disabledMessage: String? = null,
) {
    override fun toString(): String =
        "AppShortcut(manifest=$isManifest, dynamic=$isDynamic, enabled=$isEnabled, pinned=$isPinned)"
}
