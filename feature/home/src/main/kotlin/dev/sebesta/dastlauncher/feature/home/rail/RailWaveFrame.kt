package dev.sebesta.dastlauncher.feature.home.rail

internal class RailWaveFrame {
    private var geometry = RailGeometry(top = 0f, pitch = 0f, count = 0)
    private var fingerY = 0f
    private var depth = 0f
    private var sigma = 0f
    private var strength = 0f
    private var backwardLimit = 0f

    fun update(layout: RailLayout, shape: WaveShape, fingerY: Float, edgeDistance: Float, strength: Float) {
        geometry = layout.geometry
        this.fingerY = geometry.onRail(fingerY)
        this.strength = strength
        depth = shape.depth(layout.safeWidth, edgeDistance)
        val height = geometry.pitch * geometry.count
        sigma = RailWave.sigma(RailWave.tipRadius(height, shape.tipRadius), depth, height)
        backwardLimit = -shape.restInset * RELEASE_OVERSHOOT_SHARE
    }

    fun glyphOffset(index: Int): Float =
        (depth * strength * RailWave.weight(geometry.centerY(index) - fingerY, sigma)).coerceAtLeast(backwardLimit)

    private companion object {
        const val RELEASE_OVERSHOOT_SHARE = 0.35f
    }
}
