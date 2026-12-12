package dev.sebesta.dastlauncher.data.shortcuts

/**
 * One shortcut an app publishes for one launcher activity.
 *
 * @property isManifest true when the app declared it in its manifest.
 * @property isDynamic true when the app published it at run time. A shortcut that is neither is only pinned.
 * @property disabledMessage the app's own text for a disabled shortcut, when it gave one.
 */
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
    /** An app's labels can name a Private Space activity, so only the flags are printed. */
    override fun toString(): String =
        "AppShortcut(manifest=$isManifest, dynamic=$isDynamic, enabled=$isEnabled, pinned=$isPinned)"
}
