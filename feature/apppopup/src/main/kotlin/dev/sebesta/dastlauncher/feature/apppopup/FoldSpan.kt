package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp

/**
 * A vertical fold, measured from the physical left of the window.
 *
 * The sheet stays entirely on the thumb side of this span.
 */
@Immutable
data class FoldSpan(
    val start: Dp,
    val end: Dp,
)
