package dev.sebesta.dastlauncher.feature.home.rail

internal class RailBubbleDodge {
    var dodging: Boolean = false
        private set

    fun update(
        edgeDistance: Float,
        wavePeakEdgeDistance: Float,
        gap: Float,
        bubbleDiameter: Float,
    ): Boolean {
        if (!edgeDistance.isFinite()) return false
        val engage = engageDistance(wavePeakEdgeDistance, gap, bubbleDiameter)
        val disengage = disengageDistance(wavePeakEdgeDistance, gap, bubbleDiameter)
        val next = if (dodging) edgeDistance > disengage else edgeDistance >= engage
        val changed = next != dodging
        dodging = next
        return changed
    }

    fun reset() {
        dodging = false
    }

    companion object {
        private const val HALF = 0.5f

        fun engageDistance(wavePeakEdgeDistance: Float, gap: Float, bubbleDiameter: Float): Float =
            safe(wavePeakEdgeDistance) + safe(gap).coerceAtLeast(0f) + safe(bubbleDiameter).coerceAtLeast(0f) * HALF

        fun disengageDistance(wavePeakEdgeDistance: Float, gap: Float, bubbleDiameter: Float): Float =
            (engageDistance(wavePeakEdgeDistance, gap, bubbleDiameter) - safe(bubbleDiameter).coerceAtLeast(0f))
                .coerceAtLeast(0f)

        private fun safe(value: Float): Float = if (value.isFinite()) value else 0f
    }
}
