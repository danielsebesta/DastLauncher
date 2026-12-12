package dev.sebesta.dastlauncher.feature.apppopup.logic

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.feature.apppopup.FoldSpan
import dev.sebesta.dastlauncher.feature.apppopup.ThumbSide

/** Where the sheet sits: [width] wide, [x] from the physical left. */
internal data class SheetFrame(
    val width: Dp,
    val x: Dp,
)

/**
 * On a wide window the sheet is at most [PopupMetrics.MaxSheetWidth] and sits on the thumb side.
 * A fold keeps it entirely on that side. Narrow windows use the full width.
 */
internal fun sheetFrame(windowWidth: Dp, thumbSide: ThumbSide, fold: FoldSpan?): SheetFrame {
    if (windowWidth <= 0.dp) return SheetFrame(width = 0.dp, x = 0.dp)
    val pane = thumbPane(windowWidth, thumbSide, fold)
    val width = if (windowWidth >= PopupMetrics.WideWindow) {
        minOf(PopupMetrics.MaxSheetWidth, pane.width)
    } else {
        pane.width
    }
    val x = if (thumbSide == ThumbSide.Right) pane.end - width else pane.start
    return SheetFrame(width = width, x = x)
}

internal data class Pane(val start: Dp, val end: Dp) {
    val width: Dp
        get() = (end - start).coerceAtLeast(0.dp)
}

internal fun thumbPane(windowWidth: Dp, thumbSide: ThumbSide, fold: FoldSpan?): Pane {
    val full = Pane(start = 0.dp, end = windowWidth)
    if (fold == null) return full
    val start = fold.start.coerceIn(0.dp, windowWidth)
    val end = fold.end.coerceIn(start, windowWidth)
    if (end <= start) return full
    val pane = if (thumbSide == ThumbSide.Right) {
        Pane(start = end, end = windowWidth)
    } else {
        Pane(start = 0.dp, end = start)
    }
    return if (pane.width <= 0.dp) full else pane
}
