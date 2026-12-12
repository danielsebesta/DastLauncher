package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import dev.sebesta.dastlauncher.feature.apppopup.FoldSpan
import dev.sebesta.dastlauncher.feature.apppopup.RowAnchor
import dev.sebesta.dastlauncher.feature.apppopup.ThumbSide
import dev.sebesta.dastlauncher.feature.apppopup.logic.PopupMetrics
import dev.sebesta.dastlauncher.feature.apppopup.logic.rowPopupFrame
import dev.sebesta.dastlauncher.feature.apppopup.logic.thumbSpan
import kotlin.math.roundToInt

/**
 * Measures the one child card at its natural height, places it where [rowPopupFrame] says, and shows only the part
 * of it that [reveal] has grown out of the row. The layout fills the window, so the anchor's window pixels are its
 * own pixels.
 */
@Composable
internal fun RowPopupLayout(
    anchor: RowAnchor,
    thumbSide: ThumbSide,
    fold: FoldSpan?,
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
        val safe = Rect(
            left = insets.getLeft(this, layoutDirection).toFloat(),
            top = insets.getTop(this).toFloat(),
            right = width - insets.getRight(this, layoutDirection),
            bottom = height - insets.getBottom(this),
        )
        val span = thumbSpan(safe.left..safe.right, thumbSide, fold?.let { it.start.toPx()..it.end.toPx() })
        val cardWidth = minOf(PopupMetrics.RowPopupMaxWidth.toPx(), span.endInclusive - span.start)
            .coerceAtLeast(0f)
            .roundToInt()
        val card = measurables.single().measure(
            Constraints(
                minWidth = cardWidth,
                maxWidth = cardWidth,
                maxHeight = (height * PopupMetrics.ROW_POPUP_HEIGHT_FRACTION).roundToInt(),
            ),
        )
        val frame = rowPopupFrame(
            anchor = Rect(anchor.left.toFloat(), anchor.top.toFloat(), anchor.right.toFloat(), anchor.bottom.toFloat()),
            safe = safe,
            span = span,
            thumbSide = thumbSide,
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
                    start = Rect(
                        left = (anchor.left - x).toFloat().coerceIn(0f, card.width.toFloat()),
                        top = (anchor.top - y).toFloat(),
                        right = (anchor.right - x).toFloat().coerceIn(0f, card.width.toFloat()),
                        bottom = (anchor.bottom - y).toFloat(),
                    ),
                    fraction = reveal(),
                    corner = corner,
                )
            }
        }
    }
}
