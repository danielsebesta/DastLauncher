package dev.sebesta.dastlauncher.feature.home.rail

internal class RailWaveFrame {
    private var top = 0f
    private var pitch = 0f
    private var fingerY = 0f
    private var depth = 0f
    private var sigma = 0f
    private var strength = 0f
    private var backwardLimit = 0f

    fun update(
        layout: RailLayout,
        open: RailGeometry,
        shape: WaveShape,
        fingerY: Float,
        edgeDistance: Float,
        strength: Float,
    ) {
        val rest = layout.geometry
        val unfolded = strength.coerceIn(0f, 1f)
        top = rest.top + (open.top - rest.top) * unfolded
        pitch = rest.pitch + (open.pitch - rest.pitch) * unfolded
        val height = pitch * rest.count
        this.fingerY = fingerY.coerceIn(top, top + height)
        this.strength = strength
        depth = shape.depth(layout.safeWidth, edgeDistance)
        sigma = RailWave.sigma(RailWave.tipRadius(height, shape.tipRadius), depth)
        backwardLimit = -shape.restInset * RELEASE_OVERSHOOT_SHARE
    }

    fun glyphY(index: Int): Float = top + index * pitch + pitch / 2f

    fun glyphOffset(index: Int): Float =
        (depth * strength * RailWave.weight(glyphY(index) - fingerY, sigma)).coerceAtLeast(backwardLimit)

    private companion object {
        const val RELEASE_OVERSHOOT_SHARE = 0.35f
    }
}
