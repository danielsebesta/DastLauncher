package dev.sebesta.dastlauncher.core.ui.rail

class RailBubbleDodge {
    var dodging: Boolean = false
        private set

    fun update(edgeDistance: Float, wavePeak: Float, gap: Float, bubbleDiameter: Float): Boolean {
        if (!edgeDistance.isFinite()) return false
        val next = if (dodging) {
            edgeDistance > disengageDistance(wavePeak, gap)
        } else {
            edgeDistance >= engageDistance(wavePeak, gap, bubbleDiameter)
        }
        val changed = next != dodging
        dodging = next
        return changed
    }

    fun reset() {
        dodging = false
    }

    companion object {
        fun engageDistance(wavePeak: Float, gap: Float, bubbleDiameter: Float): Float =
            disengageDistance(wavePeak, gap) + bubbleDiameter.coerceAtLeast(0f)

        fun disengageDistance(wavePeak: Float, gap: Float): Float = wavePeak + gap.coerceAtLeast(0f)
    }
}
