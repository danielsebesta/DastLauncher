package dev.sebesta.dastlauncher.feature.apppopup.logic

import androidx.compose.ui.geometry.Rect
import dev.sebesta.dastlauncher.core.model.ThumbSide
import kotlin.math.max
import kotlin.math.min

/** Where the popup card sits, and whether it opened upward because it did not fit below its row. */
internal data class PopupFrame(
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

/** The card's width: at most [max], and never closer than [margin] to either edge of [span]. */
internal fun popupWidth(span: ClosedFloatingPointRange<Float>, max: Float, margin: Float): Float =
    min(max, span.endInclusive - span.start - 2 * margin).coerceAtLeast(0f)

/**
 * The card is centred in [span], so the gap to both edges is the same. Vertically it follows its row when it has one:
 * its top edge is the row's top edge and it extends downward, or, when it would not fit below, its bottom edge is the
 * row's bottom edge and it extends upward. Without a row it is centred in [safe]. Either way it moves only as far as
 * needed to stay inside [safe].
 */
internal fun popupFrame(
    anchor: Rect?,
    safe: Rect,
    span: ClosedFloatingPointRange<Float>,
    width: Float,
    height: Float,
): PopupFrame {
    val left = span.start + (span.endInclusive - span.start - width) / 2
    val fitted = min(height, safe.height)
    val growsUp = anchor != null && anchor.top + fitted > safe.bottom
    val wanted = when {
        anchor == null -> safe.top + (safe.height - fitted) / 2
        growsUp -> anchor.bottom - fitted
        else -> anchor.top
    }
    val top = wanted.coerceIn(safe.top, max(safe.top, safe.bottom - fitted))
    return PopupFrame(Rect(left, top, left + width, top + fitted), growsUp)
}
