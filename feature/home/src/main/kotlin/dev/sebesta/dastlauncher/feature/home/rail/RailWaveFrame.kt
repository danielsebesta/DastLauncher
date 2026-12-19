package dev.sebesta.dastlauncher.feature.home.rail

/**
 * One frame of the wave, from the finger and the reveal: where each glyph is drawn and where the bubble goes. The
 * rail and the bubble both read it, so the bubble is always level with the glyph it names. Pixels, window space.
 *
 * @param fingerY the finger's height; [edgeDistance] its distance from the thumb-side safe edge.
 * @param strength the wave's reveal, 0 at rest and 1 with a finger down.
 */
internal class RailWaveFrame(
    private val layout: RailLayout,
    private val shape: WaveShape,
    private val fingerY: Float,
    edgeDistance: Float,
    private val strength: Float,
    bubbleDiameter: Float,
) {
    private val geometry = layout.geometry
    private val sigma = RailWave.sigma(geometry.bottom - geometry.top)
    private val depth = shape.depth(layout, edgeDistance, bubbleDiameter)

    /** The glyph's centre height: its slot, parted from its neighbours around the finger. */
    fun glyphY(index: Int): Float {
        val rest = geometry.centerY(index)
        return rest + RailWave.spread(rest - fingerY, geometry.pitch, strength)
    }

    /** How far the glyph moved inward from its rest line. */
    fun glyphOffset(index: Int): Float = RailWave.offset(geometry.centerY(index) - fingerY, sigma, depth, strength)

    /** The wave's weight at the glyph, 0 to 1, for its opacity. */
    fun glyphWeight(index: Int): Float = RailWave.weight(geometry.centerY(index) - fingerY, sigma) * strength

    /** The bubble for the glyph at [index]: level with it, beside it toward the middle, between [minY] and [maxY]. */
    fun bubble(index: Int, diameter: Float, minY: Float, maxY: Float): BubblePlacement = BubbleLayout.place(
        letterY = glyphY(index),
        letterOffset = glyphOffset(index),
        diameter = diameter,
        gap = shape.gap + shape.glyphHalfWidth,
        restInset = shape.restInset,
        layout = layout,
        minY = minY,
        maxY = maxY,
    )
}
