package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable

/** Where the row the popup grows out of is, in window pixels. */
@Immutable
data class RowAnchor(
    val left: Int,
    val top: Int,
    val right: Int,
    val bottom: Int,
)
