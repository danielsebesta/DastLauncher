package dev.sebesta.dastlauncher.feature.home.rail

import dev.sebesta.dastlauncher.core.model.ThumbSide
import kotlin.math.exp

/**
 * The bow the glyphs make around the finger (home and rail spec rule 29), as pure arithmetic in pixels. Glyphs move;
 * they are never scaled. Every function answers a finite number for any input, so a zero-height rail or a window
 * narrower than the bubble never draws a glyph at NaN.
 *
 * Positions follow the finger in the same frame: only the wave's reveal ([offset]'s `strength`) is animated.
 */
internal object RailWave {
    /** The curve's standard deviation as a share of the rail's height, so a short rail gets a tighter bow. */
    const val SIGMA_SHARE = 0.40f
    const val REST_OPACITY = 0.5f

    /** How far the glyphs beside the finger part vertically at most, in rail pitches. */
    const val SPREAD_PITCHES = 0.45f

    /** The width of that parting, in rail pitches: the glyphs two or three slots away move most. */
    const val SPREAD_SIGMA_PITCHES = 1.5f

    fun sigma(railHeight: Float): Float = SIGMA_SHARE * railHeight.finiteOrZero().coerceAtLeast(0f)

    /** 1 at the finger's height, falling off on a Gaussian of [sigma]; a point when [sigma] is zero. */
    fun weight(distance: Float, sigma: Float): Float {
        if (!distance.isFinite()) return 0f
        if (!(sigma > 0f) || !sigma.isFinite()) return if (distance == 0f) 1f else 0f
        return exp(-(distance * distance) / (2f * sigma * sigma))
    }

    /**
     * The deepest the peak may reach: the safe width less the glyph's rest inset, half a glyph, the gap and the bubble
     * beside the peak and a margin at the far edge, so the wave can cross the whole window and the bubble is never cut.
     */
    fun ceiling(
        safeWidth: Float,
        restInset: Float,
        bubbleDiameter: Float,
        gap: Float,
        margin: Float,
        glyphHalfWidth: Float = 0f,
    ): Float = (safeWidth - restInset - glyphHalfWidth - gap - bubbleDiameter - margin).finiteOrZero()
        .coerceAtLeast(0f)

    /**
     * The peak depth `d`: [base] while the finger is at the rail, growing one to one with how far the finger has
     * travelled inward of the glyphs' rest line, and held under [ceiling].
     */
    fun depth(base: Float, fingerTravel: Float, ceiling: Float): Float {
        val wanted = base.finiteOrZero().coerceAtLeast(0f) + fingerTravel.finiteOrZero().coerceAtLeast(0f)
        return wanted.coerceAtMost(ceiling.finiteOrZero().coerceAtLeast(0f))
    }

    /**
     * How far a glyph [distance] from the finger's height shifts inward: `d * exp(-distance² / 2σ²)`, scaled by
     * [strength], which is 0 with no finger down and 1 with one, so the wave grows and settles with it.
     */
    fun offset(distance: Float, sigma: Float, depth: Float, strength: Float): Float =
        depth.finiteOrZero().coerceAtLeast(0f) * weight(distance, sigma) * strength.finiteOrZero().coerceIn(0f, 1f)

    /**
     * How far a glyph [distance] below the finger moves further down (above it, further up), so the glyphs around
     * the peak part and each one reads on its own. It is the slope of a Gaussian: zero at the finger and far away,
     * largest a slot or two out, and small enough that the glyphs never change order.
     */
    fun spread(distance: Float, pitch: Float, strength: Float): Float {
        if (!distance.isFinite() || !(pitch > 0f) || !pitch.isFinite()) return 0f
        val sigma = SPREAD_SIGMA_PITCHES * pitch
        val u = distance / sigma
        return SPREAD_PITCHES * pitch * u * exp(-u * u / 2f) * strength.finiteOrZero().coerceIn(0f, 1f)
    }

    /** The glyph's x after an inward [offset] from [restX]; inward is toward the middle for either thumb side. */
    fun glyphX(restX: Float, offset: Float, thumbSide: ThumbSide): Float = restX + thumbSide.inwardSign * offset

    fun opacity(weight: Float): Float = REST_OPACITY + (1f - REST_OPACITY) * weight.coerceIn(0f, 1f)

    private fun Float.finiteOrZero(): Float = if (isFinite()) this else 0f
}
