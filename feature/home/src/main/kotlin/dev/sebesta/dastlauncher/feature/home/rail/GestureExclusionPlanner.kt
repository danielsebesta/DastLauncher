package dev.sebesta.dastlauncher.feature.home.rail

import dev.sebesta.dastlauncher.core.model.ThumbSide
import kotlin.math.min

internal object GestureExclusionPlanner {
    const val MAX_HEIGHT_DP = 200f

    fun plan(
        strip: PxRect,
        density: Float,
        thumbSide: ThumbSide,
        visible: Boolean = true,
        systemGestureLeftPx: Float = Float.POSITIVE_INFINITY,
        systemGestureRightPx: Float = Float.POSITIVE_INFINITY,
    ): List<PxRect> {
        val insetOnThumbSide = if (thumbSide == ThumbSide.Right) systemGestureRightPx else systemGestureLeftPx
        if (!visible) return emptyList()
        val hasArea = strip.width > 0f && strip.height > 0f
        if (density <= 0f || !hasArea || insetOnThumbSide <= 0f) return emptyList()
        val height = min(strip.height, MAX_HEIGHT_DP * density)
        return listOf(strip.copy(top = strip.bottom - height))
    }
}
