package dev.sebesta.dastlauncher.feature.home.rail

import dev.sebesta.dastlauncher.core.model.ThumbSide

/**
 * Puts the letter bubble beside the selected glyph where the wave carried it, on the side toward the middle of the
 * window (home and rail spec rule 28). Distances are in pixels.
 */
internal object BubbleLayout {
    /**
     * [letterY] is the selected glyph's centre and [letterOffset] how far the wave moved it inward from [restInset].
     * The bubble keeps [gap] from the glyph's centre, stays inside the safe edges and is centred on the glyph's
     * height, past the rail's ends if need be; only [minY] and [maxY], the window less its system bars, hold it back.
     */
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
        // Kept inside the safe edges, so a landscape navigation bar or cutout does not cover the bubble.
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
