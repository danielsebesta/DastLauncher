package dev.sebesta.dastlauncher.feature.home.rail

/** How far the wave pushes the glyphs inward at its peak, in pixels (home and rail spec rule 29). */
internal data class WaveReach(
    val base: Float,
    val deadZone: Float,
    val cap: Float,
    val gain: Float = DEFAULT_GAIN,
) {
    fun at(edgeDistance: Float): Float =
        (base + gain * (edgeDistance - deadZone).coerceAtLeast(0f)).coerceAtMost(cap)

    companion object {
        const val DEFAULT_GAIN = 0.4f
    }
}
