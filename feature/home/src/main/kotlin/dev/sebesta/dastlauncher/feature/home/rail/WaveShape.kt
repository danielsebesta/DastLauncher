package dev.sebesta.dastlauncher.feature.home.rail

internal data class WaveShape(
    val base: Float,
    val restInset: Float,
    val gap: Float,
    val margin: Float,
    val glyphHalfWidth: Float = 0f,
    val share: Float = 1f,
    val baseShare: Float = 0f,
) {
    val isActive: Boolean
        get() = share > 0f && (base > 0f || baseShare > 0f)

    fun depth(layout: RailLayout, edgeDistance: Float, bubbleDiameter: Float): Float {
        val ceiling = ceiling(layout, bubbleDiameter)
        return share.coerceIn(0f, 1f) * RailWave.depth(baseFor(layout), edgeDistance - restInset, ceiling)
    }

    fun pullProgress(layout: RailLayout, edgeDistance: Float, bubbleDiameter: Float): Float {
        val base = baseFor(layout)
        val ceiling = ceiling(layout, bubbleDiameter)
        val span = ceiling - base
        if (!(span > 0f) || !span.isFinite()) return 0f
        val rawDepth = RailWave.depth(base, edgeDistance - restInset, ceiling)
        return ((rawDepth - base) / span).coerceIn(0f, 1f)
    }

    fun maxDepth(layout: RailLayout, bubbleDiameter: Float): Float =
        share.coerceIn(0f, 1f) * ceiling(layout, bubbleDiameter)

    fun peakEdgeDistance(layout: RailLayout, bubbleDiameter: Float): Float =
        restInset.finiteOrZero().coerceAtLeast(0f) + maxDepth(layout, bubbleDiameter)

    private fun ceiling(layout: RailLayout, bubbleDiameter: Float): Float = RailWave.ceiling(
        layout.safeWidth,
        restInset,
        bubbleDiameter,
        gap,
        margin,
        glyphHalfWidth,
    )

    private fun baseFor(layout: RailLayout): Float {
        val shared = layout.safeWidth.finiteOrZero().coerceAtLeast(0f) *
            baseShare.finiteOrZero().coerceAtLeast(0f)
        return maxOf(base.finiteOrZero().coerceAtLeast(0f), shared)
    }

    private fun Float.finiteOrZero(): Float = if (isFinite()) this else 0f

    companion object {
        val None = WaveShape(base = 0f, restInset = 0f, gap = 0f, margin = 0f, share = 0f)
    }
}
