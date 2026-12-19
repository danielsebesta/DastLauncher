package dev.sebesta.dastlauncher.feature.home.ui

import kotlin.math.roundToInt

internal data class ColumnBackPreview(val index: Int, val offset: Int)

internal fun columnBackPreviewScroll(
    progress: Float,
    startIndex: Int,
    startOffset: Int,
): ColumnBackPreview {
    val remain = 1f - progress.coerceIn(0f, 1f)
    if (remain >= 1f) return ColumnBackPreview(index = startIndex, offset = startOffset)
    if (remain <= 0f) return ColumnBackPreview(index = 0, offset = 0)
    if (startIndex <= 0) {
        return ColumnBackPreview(index = 0, offset = (startOffset * remain).roundToInt())
    }
    val index = (startIndex * remain).toInt().coerceAtLeast(0)
    val offset = when {
        index == 0 -> (startOffset * remain).roundToInt()
        index == startIndex -> startOffset
        else -> 0
    }
    return ColumnBackPreview(index = index, offset = offset)
}

internal fun scrimVisibleDuringBack(fraction: Float, backProgress: Float): Float =
    fraction * (1f - backProgress.coerceIn(0f, 1f))
