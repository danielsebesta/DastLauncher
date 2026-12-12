package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable

/**
 * One shortcut of the entry the sheet is showing.
 *
 * @property manifest true when the app declared it; false when it is dynamic.
 * @property pinned true when it is already a favourite or a folder member.
 */
@Immutable
data class PopupShortcut(
    val id: String,
    val shortLabel: String,
    val longLabel: String,
    val rank: Int,
    val manifest: Boolean,
    val enabled: Boolean = true,
    val pinned: Boolean = false,
)
