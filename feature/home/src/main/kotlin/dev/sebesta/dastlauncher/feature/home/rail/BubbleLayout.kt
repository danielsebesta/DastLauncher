package dev.sebesta.dastlauncher.feature.home.rail

import dev.sebesta.dastlauncher.feature.home.data.ThumbSide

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
        val edgeDistance = (layout.strip.width + waveReach + gap + radius)
            .coerceIn(radius, (layout.windowWidth - radius).coerceAtLeast(radius))
        val centerX = if (layout.thumbSide == ThumbSide.Right) layout.windowWidth - edgeDistance else edgeDistance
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
