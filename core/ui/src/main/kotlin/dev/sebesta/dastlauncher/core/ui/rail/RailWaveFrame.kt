package dev.sebesta.dastlauncher.core.ui.rail

class RailWaveFrame {
    private var top = 0f
    private var pitch = 0f
    private var fingerY = 0f
    private var depth = 0f
    private var sigma = 0f
    private var strength = 0f
    private var backwardLimit = 0f

    fun update(
        layout: RailLayout,
        shape: WaveShape,
        fingerY: Float,
        edgeDistance: Float,
        strength: Float,
        travel: Float = 0f,
    ) {
        val rest = layout.geometry
        top = rest.top + travel
        pitch = rest.pitch
        val height = pitch * rest.count
        this.fingerY = fingerY.coerceIn(top, top + height)
        this.strength = strength
        depth = shape.depth(layout.safeWidth, edgeDistance)
        sigma = RailWave.sigma(height)
        backwardLimit = -shape.restInset * RELEASE_OVERSHOOT_SHARE
    }

    fun glyphY(index: Int): Float = top + index * pitch + pitch / 2f

    fun glyphOffset(index: Int): Float =
        (depth * strength * RailWave.weight(glyphY(index) - fingerY, sigma)).coerceAtLeast(backwardLimit)

    fun glyphOpacity(index: Int, selected: Boolean = false): Float {
        if (selected) return 1f
        return RailWave.opacity(RailWave.weight(glyphY(index) - fingerY, sigma) * strength.coerceIn(0f, 1f))
    }

    private companion object {
        const val RELEASE_OVERSHOOT_SHARE = 0.35f
    }
}
