package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable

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
