package dev.sebesta.dastlauncher.feature.home.rail

import dev.sebesta.dastlauncher.feature.home.data.ThumbSide
import kotlin.math.min

/**
 * Chooses the part of the strip to shield from the system back gesture. The system takes into account at most
 * 200 dp of vertical extent per edge and drops anything beyond that from the top in practice, so a single band
 * anchored to the bottom of the strip — where the thumb reaches — is requested (home and rail spec, section 6).
 */
internal object GestureExclusionPlanner {
    /** The most vertical extent the system will shield on one edge, in dp. */
    const val MAX_HEIGHT_DP = 200f

    /**
     * Returns the one exclusion band for the strip: the whole strip when it fits under [MAX_HEIGHT_DP] at
     * [density], otherwise its bottom [MAX_HEIGHT_DP] at [density]. Returns no band while the rail is not
     * [visible], or when the system-gesture inset on the [thumbSide] edge is zero — with three-button
     * navigation there is no back gesture on that edge to shield against. An inset left at its default is
     * treated as present.
     */
    fun plan(
        strip: PxRect,
        density: Float,
        thumbSide: ThumbSide,
        visible: Boolean = true,
        systemGestureLeftPx: Float = Float.POSITIVE_INFINITY,
        systemGestureRightPx: Float = Float.POSITIVE_INFINITY,
    ): List<PxRect> {
        val insetOnThumbSide = if (thumbSide == ThumbSide.Right) systemGestureRightPx else systemGestureLeftPx
        if (!visible) return emptyList()
        val hasArea = strip.width > 0f && strip.height > 0f
        if (density <= 0f || !hasArea || insetOnThumbSide <= 0f) return emptyList()
        val height = min(strip.height, MAX_HEIGHT_DP * density)
        return listOf(strip.copy(top = strip.bottom - height))
    }
}
