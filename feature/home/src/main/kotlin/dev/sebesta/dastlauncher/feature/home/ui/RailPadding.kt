package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.model.ThumbSide
import kotlin.math.max

/**
 * Where rows, headers and the glance header start, from the left edge: the same 24 dp margin for both thumb sides,
 * pushed past the strip when the rail is on the left (home and rail spec rule 6).
 */
internal fun contentStart(thumbSide: ThumbSide, stripWidth: Dp): Dp = when (thumbSide) {
    ThumbSide.Right -> HomeTokens.RowStartMargin
    ThumbSide.Left -> max(HomeTokens.RowStartMargin.value, (stripWidth + HomeTokens.StripGap).value).dp
}

/** Keeps rows out from under the rail strip, by physical edge (home and rail spec rule 6). */
internal fun railPadding(
    thumbSide: ThumbSide,
    stripWidth: Dp,
    top: Dp = 0.dp,
    bottom: Dp = 0.dp,
): PaddingValues = PaddingValues.Absolute(
    left = contentStart(thumbSide, stripWidth),
    top = top,
    right = if (thumbSide ==
        ThumbSide.Right
    ) {
        max(stripWidth.value, HomeTokens.RowEndMargin.value).dp
    } else {
        HomeTokens.RowEndMargin
    },
    bottom = bottom,
)
