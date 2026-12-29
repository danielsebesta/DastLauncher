package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import dev.sebesta.dastlauncher.core.model.ThumbSide
import kotlin.math.max

internal fun railOnStart(thumbSide: ThumbSide, direction: LayoutDirection): Boolean =
    (thumbSide == ThumbSide.Left) == (direction == LayoutDirection.Ltr)

internal fun contentStart(
    thumbSide: ThumbSide,
    stripWidth: Dp,
    direction: LayoutDirection = LayoutDirection.Ltr,
): Dp = if (railOnStart(thumbSide, direction)) {
    max(HomeTokens.RowStartMargin.value, (stripWidth + HomeTokens.StripGap).value).dp
} else {
    HomeTokens.RowStartMargin
}

internal fun railPadding(
    thumbSide: ThumbSide,
    stripWidth: Dp,
    top: Dp = 0.dp,
    bottom: Dp = 0.dp,
    thumbSideClear: Dp = 0.dp,
    direction: LayoutDirection = LayoutDirection.Ltr,
): PaddingValues {
    val start = contentStart(thumbSide, stripWidth, direction)
    val (startEdge, endEdge) = if (railOnStart(thumbSide, direction)) {
        max(start, thumbSideClear) to HomeTokens.RowEndMargin
    } else {
        start to max(max(stripWidth, HomeTokens.RowEndMargin), thumbSideClear)
    }
    return if (direction == LayoutDirection.Ltr) {
        PaddingValues.Absolute(left = startEdge, top = top, right = endEdge, bottom = bottom)
    } else {
        PaddingValues.Absolute(left = endEdge, top = top, right = startEdge, bottom = bottom)
    }
}
