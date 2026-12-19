package dev.sebesta.dastlauncher.feature.home.rail

/**
 * The wave's fixed sizes in pixels. [restInset] is how far a glyph's centre sits from the thumb-side safe edge at rest;
 * [glyphHalfWidth] is half the widest glyph; [share] shrinks the whole depth, for battery saver (design brief,
 * section 11).
 */
internal data class WaveShape(
    val base: Float,
    val restInset: Float,
    val gap: Float,
    val margin: Float,
    val glyphHalfWidth: Float = 0f,
    val share: Float = 1f,
) {
    /** The peak depth for a finger [edgeDistance] from the thumb-side safe edge and a bubble [bubbleDiameter] wide. */
    fun depth(layout: RailLayout, edgeDistance: Float, bubbleDiameter: Float): Float {
        val ceiling = RailWave.ceiling(layout.safeWidth, restInset, bubbleDiameter, gap, margin, glyphHalfWidth)
        return share.coerceIn(0f, 1f) * RailWave.depth(base, edgeDistance - restInset, ceiling)
    }

    companion object {
        val None = WaveShape(base = 0f, restInset = 0f, gap = 0f, margin = 0f)
    }
}
