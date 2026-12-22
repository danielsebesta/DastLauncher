package dev.sebesta.dastlauncher.feature.home.rail

import dev.sebesta.dastlauncher.core.model.ThumbSide

internal object GestureExclusionPlanner {
    fun plan(
        strip: PxRect,
        thumbSide: ThumbSide,
        visible: Boolean = true,
        systemGestureLeftPx: Float = Float.POSITIVE_INFINITY,
        systemGestureRightPx: Float = Float.POSITIVE_INFINITY,
    ): List<PxRect> {
        val insetOnThumbSide = if (thumbSide == ThumbSide.Right) systemGestureRightPx else systemGestureLeftPx
        if (!visible) return emptyList()
        val hasArea = strip.width > 0f && strip.height > 0f
        return if (hasArea && insetOnThumbSide > 0f) listOf(strip) else emptyList()
    }
}
