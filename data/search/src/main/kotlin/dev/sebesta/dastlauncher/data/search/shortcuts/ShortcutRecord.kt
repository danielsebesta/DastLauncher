package dev.sebesta.dastlauncher.data.search.shortcuts

/**
 * One shortcut of one app.
 *
 * @property id the launcher's own shortcut id, unique within the package
 * @property shortLabel the label the app shows first; the row's title and its first text
 * @property longLabel the longer label, matched as well when the app writes it differently
 */
internal class ShortcutRecord(
    val id: String,
    val shortLabel: String?,
    val longLabel: String?,
)
