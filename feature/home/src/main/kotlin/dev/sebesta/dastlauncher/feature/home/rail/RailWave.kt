package dev.sebesta.dastlauncher.feature.home.rail

import kotlin.math.exp
import kotlin.math.sqrt

internal object RailWave {
    const val TIP_RADIUS_SHARE = 0.16f

    fun tipRadius(railHeight: Float, smallest: Float = 0f): Float =
        (railHeight * TIP_RADIUS_SHARE).coerceAtLeast(smallest).coerceAtLeast(0f)

    const val WIDEST_BELLY_SHARE = 0.24f

    const val SMALLEST_TIP_SHARE = 0.72f

    fun sigma(tipRadius: Float, depth: Float, railHeight: Float = Float.POSITIVE_INFINITY): Float {
        val wanted = sqrt(tipRadius * depth.coerceAtLeast(0f))
        val stillRound = wanted * sqrt(SMALLEST_TIP_SHARE)
        return minOf(wanted, maxOf(railHeight * WIDEST_BELLY_SHARE, stillRound))
    }

    fun weight(distance: Float, sigma: Float): Float {
        if (!(sigma > 0f)) return if (distance == 0f) 1f else 0f
        val u = distance / sigma
        return exp(-u * u / 2f)
    }
}
