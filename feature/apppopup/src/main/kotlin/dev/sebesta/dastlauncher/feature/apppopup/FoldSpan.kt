package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp

@Immutable
data class FoldSpan(
    val start: Dp,
    val end: Dp,
)
