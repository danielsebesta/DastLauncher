package dev.sebesta.dastlauncher.feature.home.rail

internal class RailWaveFrame(
    private val layout: RailLayout,
    private val shape: WaveShape,
    private val fingerY: Float,
    private val edgeDistance: Float,
    private val strength: Float,
    private val dodge: Float = 0f,
) {
    private val geometry = layout.geometry
    private val pullProgress = shape.pullProgress(layout, edgeDistance)
    private val sigma = RailWave.sigma(geometry.bottom - geometry.top, RailWave.sigmaShare(pullProgress))
    private val depth = shape.depth(layout, edgeDistance)

    fun glyphY(index: Int): Float {
        val rest = geometry.centerY(index)
        return rest + RailWave.spread(rest - fingerY, geometry.pitch, strength)
    }

    fun glyphOffset(index: Int): Float = RailWave.offset(geometry.centerY(index) - fingerY, sigma, depth, strength)

    fun glyphWeight(index: Int): Float = RailWave.weight(geometry.centerY(index) - fingerY, sigma) * strength

    fun bubble(index: Int, diameter: Float, minY: Float, maxY: Float): BubblePlacement = BubbleLayout.place(
        letterY = glyphY(index),
        letterOffset = glyphOffset(index),
        diameter = diameter,
        gap = shape.gap + shape.glyphHalfWidth,
        restInset = shape.restInset,
        layout = layout,
        minY = minY,
        maxY = maxY,
        dodge = dodge,
        fingerEdge = edgeDistance,
        fingerClearance = shape.fingerClearance,
    )
}
