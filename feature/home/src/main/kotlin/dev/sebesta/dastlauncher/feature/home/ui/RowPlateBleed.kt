package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.model.ThumbSide

/**
 * How far a row reaches past its slot on the left and the right, for the plate it wears in use: the row pads its own
 * content by the same amounts, so the icon and the label stay exactly on the column's axis while the plate wraps both
 * with room to spare, and the touch target grows with it.
 *
 * The plate never reaches into the rail strip: toward the strip it stops at the gap the column already keeps. Both
 * are physical edges, so a right-to-left row's plate mirrors with its content while the strip stays put.
 */
@Immutable
internal data class RowPlateBleed(val left: Dp, val right: Dp) {
    private val defaultRowPadding = PaddingValues.Absolute(
        left = left,
        top = HomeTokens.RowVerticalPadding,
        right = right,
        bottom = HomeTokens.RowVerticalPadding,
    )

    /** The row's content padding: the bleed on each side, so the content does not move. */
    fun contentPadding(vertical: Dp): PaddingValues =
        if (vertical == HomeTokens.RowVerticalPadding) {
            defaultRowPadding
        } else {
            PaddingValues.Absolute(left = left, top = vertical, right = right, bottom = vertical)
        }

    companion object {
        private val railOnStartLtr = RowPlateBleed(HomeTokens.StripGap, Sizes.RowPlateInset)
        private val railOnStartRtl = RowPlateBleed(Sizes.RowPlateInset, HomeTokens.StripGap)
        private val railOnEndLtr = RowPlateBleed(Sizes.RowPlateInset, 0.dp)
        private val railOnEndRtl = RowPlateBleed(0.dp, Sizes.RowPlateInset)

        fun of(thumbSide: ThumbSide, direction: LayoutDirection = LayoutDirection.Ltr): RowPlateBleed =
            if (railOnStart(thumbSide, direction)) {
                if (direction == LayoutDirection.Ltr) railOnStartLtr else railOnStartRtl
            } else {
                if (direction == LayoutDirection.Ltr) railOnEndLtr else railOnEndRtl
            }
    }
}

/** Widens the row by [bleed] past each side of its slot. */
internal fun Modifier.rowPlateBleed(bleed: RowPlateBleed): Modifier = layout { measurable, constraints ->
    val left = bleed.left.roundToPx()
    val right = bleed.right.roundToPx()
    val placeable = measurable.measure(constraints.offset(horizontal = left + right))
    val width = (placeable.width - left - right).coerceIn(constraints.minWidth, constraints.maxWidth)
    layout(width, placeable.height) { placeable.place(-left, 0) }
}
