package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import dev.sebesta.dastlauncher.core.model.ThumbSide
import kotlin.math.max

/**
 * Whether the rail strip sits on the reading-start edge: the thumb side is a physical edge, while the rows' start
 * follows the language (left in a left-to-right language, right in Arabic or Hebrew).
 */
internal fun railOnStart(thumbSide: ThumbSide, direction: LayoutDirection): Boolean =
    (thumbSide == ThumbSide.Left) == (direction == LayoutDirection.Ltr)

/**
 * Where rows, headers and the glance header start, from the reading-start edge: the same 24 dp margin for both thumb
 * sides, pushed past the strip when the rail is on that edge (home and rail spec rule 6).
 */
internal fun contentStart(
    thumbSide: ThumbSide,
    stripWidth: Dp,
    direction: LayoutDirection = LayoutDirection.Ltr,
): Dp = if (railOnStart(thumbSide, direction)) {
    max(HomeTokens.RowStartMargin.value, (stripWidth + HomeTokens.StripGap).value).dp
} else {
    HomeTokens.RowStartMargin
}

/**
 * Keeps rows out from under the rail strip, by physical edge (home and rail spec rule 6), and at least [thumbSideClear]
 * from the thumb-side edge, where a compact window keeps the Dast Button beside the rows rather than under them. The
 * rows' start margin goes on the [direction]'s start edge, so a right-to-left language reads from the right.
 */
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
