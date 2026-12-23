package dev.sebesta.dastlauncher.feature.home.rail

import kotlin.math.exp
import kotlin.math.min

internal data class WaveShape(
    val restInset: Float,
    val lead: Float,
    val margin: Float,
    val give: Float,
    val tipRadius: Float = 0f,
    val reachShare: Float = 1f,
) {
    val isActive: Boolean get() = lead > 0f

    fun peak(safeWidth: Float, edgeDistance: Float): Float {
        val wanted = edgeDistance.coerceAtLeast(0f) + lead
        val limit = limit(safeWidth)
        val softening = give.coerceAtMost(limit - restInset).coerceAtLeast(0f)
        val knee = limit - softening
        return when {
            wanted <= knee -> wanted
            softening == 0f -> limit
            else -> limit - softening * exp(-(wanted - knee) / softening)
        }
    }

    fun depth(safeWidth: Float, edgeDistance: Float): Float =
        (peak(safeWidth, edgeDistance) - restInset).coerceAtLeast(0f)

    private fun limit(safeWidth: Float): Float = min(
        safeWidth - margin,
        safeWidth * reachShare,
    ).coerceAtLeast(restInset)

    companion object {
        val None = WaveShape(restInset = 0f, lead = 0f, margin = 0f, give = 0f)
    }
}
