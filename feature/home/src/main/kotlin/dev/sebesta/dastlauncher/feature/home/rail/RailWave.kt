package dev.sebesta.dastlauncher.feature.home.rail

import dev.sebesta.dastlauncher.core.model.ThumbSide
import kotlin.math.exp
import kotlin.math.sqrt

internal object RailWave {
    const val SIGMA_SHARE = 0.55f
    const val DEEP_SIGMA_SHARE = 0.85f
    const val TIP_RADIUS_SHARE = 0.16f
    const val REST_OPACITY = 0.5f

    const val SPREAD_PITCHES = 0.45f

    const val SPREAD_SIGMA_PITCHES = 1.5f

    fun sigma(railHeight: Float, share: Float = SIGMA_SHARE): Float =
        share.finiteOrZero().coerceAtLeast(0f) * railHeight.finiteOrZero().coerceAtLeast(0f)

    fun sigmaShare(pullProgress: Float): Float =
        SIGMA_SHARE + (DEEP_SIGMA_SHARE - SIGMA_SHARE) * pullProgress.finiteOrZero().coerceIn(0f, 1f)

    fun weight(distance: Float, sigma: Float): Float {
        if (!distance.isFinite()) return 0f
        if (!(sigma > 0f) || !sigma.isFinite()) return if (distance == 0f) 1f else 0f
        val tipRadius = sigma * TIP_RADIUS_SHARE
        val denominator = sigma - tipRadius
        if (!(denominator > 0f)) return if (distance == 0f) 1f else 0f
        val smoothed = sqrt(distance * distance + tipRadius * tipRadius)
        return ((sigma - smoothed) / denominator).coerceIn(0f, 1f)
    }

    fun ceiling(
        safeWidth: Float,
        restInset: Float,
        bubbleDiameter: Float,
        gap: Float,
        margin: Float,
        glyphHalfWidth: Float = 0f,
    ): Float = (safeWidth - restInset - glyphHalfWidth - gap - bubbleDiameter - margin).finiteOrZero()
        .coerceAtLeast(0f)

    fun depth(base: Float, fingerTravel: Float, ceiling: Float): Float {
        val wanted = base.finiteOrZero().coerceAtLeast(0f) + fingerTravel.finiteOrZero().coerceAtLeast(0f)
        return wanted.coerceAtMost(ceiling.finiteOrZero().coerceAtLeast(0f))
    }

    fun offset(distance: Float, sigma: Float, depth: Float, strength: Float): Float =
        depth.finiteOrZero().coerceAtLeast(0f) * weight(distance, sigma) * strength.finiteOrZero().coerceIn(0f, 1f)

    fun spread(distance: Float, pitch: Float, strength: Float): Float {
        if (!distance.isFinite() || !(pitch > 0f) || !pitch.isFinite()) return 0f
        val sigma = SPREAD_SIGMA_PITCHES * pitch
        val u = distance / sigma
        return SPREAD_PITCHES * pitch * u * exp(-u * u / 2f) * strength.finiteOrZero().coerceIn(0f, 1f)
    }

    fun glyphX(restX: Float, offset: Float, thumbSide: ThumbSide): Float = restX + thumbSide.inwardSign * offset

    fun opacity(weight: Float): Float = REST_OPACITY + (1f - REST_OPACITY) * weight.coerceIn(0f, 1f)

    private fun Float.finiteOrZero(): Float = if (isFinite()) this else 0f
}
