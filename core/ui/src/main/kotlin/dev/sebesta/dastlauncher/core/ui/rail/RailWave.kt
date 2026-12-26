package dev.sebesta.dastlauncher.core.ui.rail

import kotlin.math.exp

object RailWave {
    const val SIGMA_SHARE = 0.30f

    const val REST_OPACITY = 0.65f

    fun sigma(railHeight: Float): Float = SIGMA_SHARE * railHeight.coerceAtLeast(0f)

    fun weight(distance: Float, sigma: Float): Float {
        if (!(sigma > 0f)) return if (distance == 0f) 1f else 0f
        val u = distance / sigma
        return exp(-u * u / 2f)
    }

    fun opacity(weight: Float): Float = REST_OPACITY + (1f - REST_OPACITY) * weight.coerceIn(0f, 1f)
}
