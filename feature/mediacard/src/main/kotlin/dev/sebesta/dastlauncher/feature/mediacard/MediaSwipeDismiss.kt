package dev.sebesta.dastlauncher.feature.mediacard

import kotlin.math.abs

internal const val DISMISS_WIDTH_FRACTION = 0.35f

internal fun mediaSwipeDismisses(offsetPx: Float, widthPx: Float): Boolean =
    widthPx > 0f && abs(offsetPx) >= widthPx * DISMISS_WIDTH_FRACTION

internal fun mediaSwipeAlpha(offsetPx: Float, widthPx: Float): Float =
    if (widthPx <= 0f) 1f else (1f - abs(offsetPx) / widthPx).coerceIn(0f, 1f)
