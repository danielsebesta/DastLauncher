package dev.sebesta.dastlauncher.feature.home.rail

import dev.sebesta.dastlauncher.core.model.ThumbSide

/**
 * Puts the letter bubble inward of the wave's peak and above the finger, where the thumb is not (home and rail
 * spec rule 28). Distances are in pixels.
 */
internal object BubbleLayout {
    fun place(
        fingerY: Float,
        diameter: Float,
        gap: Float,
        lift: Float,
        waveReach: Float,
        layout: RailLayout,
    ): BubblePlacement {
        val radius = diameter / 2f
        // Kept inside the safe edges, so a landscape navigation bar or cutout does not cover the bubble.
        val edgeDistance = (layout.strip.width + waveReach + gap + radius)
            .coerceIn(radius, (layout.safeWidth - radius).coerceAtLeast(radius))
        val centerX = if (layout.thumbSide == ThumbSide.Right) {
            layout.safeRight - edgeDistance
        } else {
            layout.safeLeft + edgeDistance
        }
        val low = layout.geometry.top + radius
        val high = layout.geometry.bottom - radius
        val centerY = if (low > high) {
            (layout.geometry.top + layout.geometry.bottom) / 2f
        } else {
            (fingerY - lift).coerceIn(low, high)
        }
        return BubblePlacement(centerX, centerY)
    }
}
