package dev.sebesta.dastlauncher.feature.home.rail

import dev.sebesta.dastlauncher.core.model.ThumbSide

internal object BubbleLayout {
    fun place(
        letterY: Float,
        letterOffset: Float,
        diameter: Float,
        gap: Float,
        restInset: Float,
        layout: RailLayout,
        minY: Float = 0f,
        maxY: Float = Float.POSITIVE_INFINITY,
    ): BubblePlacement {
        val radius = diameter / 2f
        val edgeDistance = (restInset + letterOffset.coerceAtLeast(0f) + gap + radius)
            .coerceIn(radius, (layout.safeWidth - radius).coerceAtLeast(radius))
        val centerX = if (layout.thumbSide == ThumbSide.Right) {
            layout.safeRight - edgeDistance
        } else {
            layout.safeLeft + edgeDistance
        }
        val low = minY + radius
        val high = maxY - radius
        val centerY = if (low > high) (minY + maxY) / 2f else letterY.coerceIn(low, high)
        return BubblePlacement(centerX, centerY)
    }
}
