package dev.sebesta.dastlauncher.data.shortcuts

/** One shortcut's icon at one size, in one profile. Holds identifiers only, never a label. */
internal data class ShortcutIconKey(
    val packageName: String,
    val shortcutId: String,
    val profileSerial: Long,
    val sizePx: Int,
)
