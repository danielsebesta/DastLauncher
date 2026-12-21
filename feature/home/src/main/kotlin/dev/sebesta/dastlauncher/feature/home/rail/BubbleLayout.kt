package dev.sebesta.dastlauncher.feature.home.rail

import dev.sebesta.dastlauncher.core.model.ThumbSide
import kotlin.math.min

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
        dodge: Float = 0f,
        fingerEdge: Float = Float.POSITIVE_INFINITY,
        fingerClearance: Float = 0f,
    ): BubblePlacement {
        val radius = diameter / 2f
        val offset = letterOffset.coerceAtLeast(0f)
        val normal = restInset + offset + gap + radius
        val dodged = min(restInset + offset - gap - radius, fingerEdge - fingerClearance - radius)
        val progress = if (dodge.isFinite()) dodge.coerceIn(0f, 1f) else 0f
        val edgeDistance = (normal + (dodged - normal) * progress)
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
