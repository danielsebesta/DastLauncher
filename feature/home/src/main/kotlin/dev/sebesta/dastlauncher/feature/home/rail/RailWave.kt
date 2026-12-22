package dev.sebesta.dastlauncher.feature.home.rail

import kotlin.math.exp
import kotlin.math.sqrt

internal object RailWave {
    const val TIP_RADIUS_SHARE = 0.188f

    fun tipRadius(railHeight: Float, smallest: Float = 0f): Float =
        (railHeight * TIP_RADIUS_SHARE).coerceAtLeast(smallest).coerceAtLeast(0f)

    fun sigma(tipRadius: Float, depth: Float): Float = sqrt(tipRadius * depth.coerceAtLeast(0f))

    fun weight(distance: Float, sigma: Float): Float {
        if (!(sigma > 0f)) return if (distance == 0f) 1f else 0f
        val u = distance / sigma
        return exp(-u * u / 2f)
    }
}
