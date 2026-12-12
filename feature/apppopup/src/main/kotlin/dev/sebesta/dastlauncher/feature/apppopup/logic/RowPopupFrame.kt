package dev.sebesta.dastlauncher.feature.apppopup.logic

import androidx.compose.ui.geometry.Rect
import dev.sebesta.dastlauncher.feature.apppopup.ThumbSide
import kotlin.math.max
import kotlin.math.min

/** Where the popup card sits, and whether it opened upward because it did not fit below its row. */
internal data class RowPopupFrame(
    val bounds: Rect,
    val growsUp: Boolean,
)

/**
 * The horizontal range the card may use: [safe] on a flat window, and only the thumb side of a vertical [fold], so
 * the card never crosses a hinge.
 */
internal fun thumbSpan(
    safe: ClosedFloatingPointRange<Float>,
    thumbSide: ThumbSide,
    fold: ClosedFloatingPointRange<Float>?,
): ClosedFloatingPointRange<Float> {
    if (fold == null) return safe
    val pane = if (thumbSide == ThumbSide.Right) {
        max(safe.start, fold.endInclusive)..safe.endInclusive
    } else {
        safe.start..min(safe.endInclusive, fold.start)
    }
    return if (pane.endInclusive > pane.start) pane else safe
}

/**
 * The card's top edge is the row's top edge and it extends downward. When it would not fit below, its bottom edge is
 * the row's bottom edge and it extends upward. Either way it moves only as far as needed to stay inside [safe].
 */
internal fun rowPopupFrame(
    anchor: Rect,
    safe: Rect,
    span: ClosedFloatingPointRange<Float>,
    thumbSide: ThumbSide,
    width: Float,
    height: Float,
): RowPopupFrame {
    val left = if (thumbSide == ThumbSide.Right) span.endInclusive - width else span.start
    val fitted = min(height, safe.height)
    val growsUp = anchor.top + fitted > safe.bottom
    val wanted = if (growsUp) anchor.bottom - fitted else anchor.top
    val top = wanted.coerceIn(safe.top, max(safe.top, safe.bottom - fitted))
    return RowPopupFrame(Rect(left, top, left + width, top + fitted), growsUp)
}
