package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.layout.PaddingValues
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
internal class RowPlateBleed(val left: Dp, val right: Dp) {
    /** The row's content padding: the bleed on each side, so the content does not move. */
    fun contentPadding(vertical: Dp): PaddingValues =
        PaddingValues.Absolute(left = left, top = vertical, right = right, bottom = vertical)

    companion object {
        fun of(thumbSide: ThumbSide, direction: LayoutDirection = LayoutDirection.Ltr): RowPlateBleed {
            // Toward a strip on the start edge the column keeps a gap past it; on the end edge it keeps none.
            val (start, end) = if (railOnStart(thumbSide, direction)) {
                HomeTokens.StripGap to Sizes.RowPlateInset
            } else {
                Sizes.RowPlateInset to 0.dp
            }
            return if (direction == LayoutDirection.Ltr) RowPlateBleed(start, end) else RowPlateBleed(end, start)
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
