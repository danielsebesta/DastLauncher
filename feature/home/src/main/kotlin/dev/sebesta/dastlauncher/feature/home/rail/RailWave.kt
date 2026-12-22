package dev.sebesta.dastlauncher.feature.home.rail

import kotlin.math.exp
import kotlin.math.sqrt

internal object RailWave {
    const val WIDTH_SHARE = 0.434f

    fun sigma(railHeight: Float, depth: Float): Float =
        WIDTH_SHARE * sqrt(railHeight.coerceAtLeast(0f) * depth.coerceAtLeast(0f))

    fun weight(distance: Float, sigma: Float): Float {
        if (!(sigma > 0f)) return if (distance == 0f) 1f else 0f
        val u = distance / sigma
        return exp(-u * u / 2f)
    }
}
