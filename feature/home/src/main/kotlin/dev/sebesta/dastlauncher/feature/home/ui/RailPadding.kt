package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.feature.home.data.ThumbSide

/** Keeps rows out from under the rail strip, by physical edge (home and rail spec rule 6). */
internal fun railPadding(
    thumbSide: ThumbSide,
    stripWidth: Dp,
    top: Dp = 0.dp,
    bottom: Dp = 0.dp,
    margin: Dp = HomeTokens.RowHorizontalPadding,
): PaddingValues = if (thumbSide == ThumbSide.Right) {
    PaddingValues.Absolute(left = margin, top = top, right = stripWidth, bottom = bottom)
} else {
    PaddingValues.Absolute(left = stripWidth, top = top, right = margin, bottom = bottom)
}
