package dev.sebesta.dastlauncher.feature.home.rail

internal data class WaveShape(
    val base: Float,
    val restInset: Float,
    val gap: Float,
    val margin: Float,
    val glyphHalfWidth: Float = 0f,
    val share: Float = 1f,
) {
    fun depth(layout: RailLayout, edgeDistance: Float, bubbleDiameter: Float): Float {
        val ceiling = RailWave.ceiling(layout.safeWidth, restInset, bubbleDiameter, gap, margin, glyphHalfWidth)
        return share.coerceIn(0f, 1f) * RailWave.depth(base, edgeDistance - restInset, ceiling)
    }

    companion object {
        val None = WaveShape(base = 0f, restInset = 0f, gap = 0f, margin = 0f)
    }
}
