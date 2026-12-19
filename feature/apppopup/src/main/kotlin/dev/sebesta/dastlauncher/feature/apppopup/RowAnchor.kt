package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable

@Immutable
data class RowAnchor(
    val left: Int,
    val top: Int,
    val right: Int,
    val bottom: Int,
)
