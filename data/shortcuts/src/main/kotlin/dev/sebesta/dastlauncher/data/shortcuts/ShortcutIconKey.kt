package dev.sebesta.dastlauncher.data.shortcuts

internal data class ShortcutIconKey(
    val packageName: String,
    val shortcutId: String,
    val profileSerial: Long,
    val sizePx: Int,
)
