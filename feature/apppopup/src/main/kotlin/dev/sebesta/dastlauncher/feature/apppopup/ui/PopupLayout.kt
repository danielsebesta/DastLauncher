package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import dev.sebesta.dastlauncher.core.designsystem.theme.PopupSizes
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.feature.apppopup.FoldSpan
import dev.sebesta.dastlauncher.feature.apppopup.RowAnchor
import dev.sebesta.dastlauncher.feature.apppopup.logic.popupFrame
import dev.sebesta.dastlauncher.feature.apppopup.logic.popupWidth
import dev.sebesta.dastlauncher.feature.apppopup.logic.thumbSpan
import kotlin.math.roundToInt

/**
 * Measures the one child card at its natural height, places it where [popupFrame] says, and shows only the part of it
 * that [reveal] has grown out of its [anchor] row, or out of its own centre when it has no row. The layout fills the
 * window, so the anchor's window pixels are its own pixels.
 *
 * The card is centred between equal [PopupSizes.EdgeMargin] gaps and is at most [PopupSizes.MaxWidth] wide; it stays
 * [PopupSizes.VerticalMargin] clear of the system bars and the keyboard, and at most [maxHeightFraction] of the window
 * high, or [PopupSizes.ComfortableHeight] where that is more and fits.
 */
@Composable
internal fun PopupLayout(
    anchor: RowAnchor?,
    thumbSide: ThumbSide,
    fold: FoldSpan?,
    maxHeightFraction: Float,
    reveal: () -> Float,
    alpha: () -> Float,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val insets = WindowInsets.safeDrawing
    val corner = (MaterialTheme.shapes.extraLarge as? CornerBasedShape)?.topStart ?: CornerSize(0f)
    Layout(content = content, modifier = modifier.fillMaxSize()) { measurables, constraints ->
        val width = constraints.maxWidth.toFloat()
        val height = constraints.maxHeight.toFloat()
        val verticalMargin = PopupSizes.VerticalMargin.toPx()
        val comfortableHeight = PopupSizes.ComfortableHeight.toPx()
        val safe = Rect(
            left = insets.getLeft(this, layoutDirection).toFloat(),
            top = insets.getTop(this) + verticalMargin,
            right = width - insets.getRight(this, layoutDirection),
            bottom = height - insets.getBottom(this) - verticalMargin,
        )
        val span = thumbSpan(safe.left..safe.right, thumbSide, fold?.let { it.start.toPx()..it.end.toPx() })
        val cardWidth = popupWidth(span, PopupSizes.MaxWidth.toPx(), PopupSizes.EdgeMargin.toPx()).roundToInt()
        val card = measurables.single().measure(
            Constraints(
                minWidth = cardWidth,
                maxWidth = cardWidth,
                maxHeight = minOf(safe.height, maxOf(height * maxHeightFraction, comfortableHeight))
                    .coerceAtLeast(0f)
                    .roundToInt(),
            ),
        )
        val frame = popupFrame(
            anchor = anchor?.let {
                Rect(it.left.toFloat(), it.top.toFloat(), it.right.toFloat(), it.bottom.toFloat())
            },
            safe = safe,
            span = span,
            width = card.width.toFloat(),
            height = card.height.toFloat(),
        )
        val x = frame.bounds.left.roundToInt()
        val y = frame.bounds.top.roundToInt()
        layout(constraints.maxWidth, constraints.maxHeight) {
            card.placeWithLayer(x, y) {
                this.alpha = alpha()
                clip = true
                shape = RevealShape(
                    start = if (anchor != null) {
                        Rect(
                            left = (anchor.left - x).toFloat().coerceIn(0f, card.width.toFloat()),
                            top = (anchor.top - y).toFloat(),
                            right = (anchor.right - x).toFloat().coerceIn(0f, card.width.toFloat()),
                            bottom = (anchor.bottom - y).toFloat(),
                        )
                    } else {
                        Rect(Offset(card.width / 2f, card.height / 2f), 0f)
                    },
                    fraction = reveal(),
                    corner = corner,
                )
            }
        }
    }
}
