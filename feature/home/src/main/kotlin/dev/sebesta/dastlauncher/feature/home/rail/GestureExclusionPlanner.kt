package dev.sebesta.dastlauncher.feature.home.rail

import kotlin.math.max
import kotlin.math.min

/**
 * Chooses the part of the strip to shield from the system back gesture. The system takes into account at most
 * 200 dp of vertical extent, except for the home app (home and rail spec, section 6).
 */
internal object GestureExclusionPlanner {
    /** Returns the whole [strip] when [limit] is null or large enough, otherwise a band centred on the strip. */
    fun plan(strip: PxRect, limit: Float?): PxRect {
        if (limit == null || strip.height <= limit) return strip
        val centre = (strip.top + strip.bottom) / 2f
        val top = max(strip.top, min(centre - limit / 2f, strip.bottom - limit))
        return strip.copy(top = top, bottom = top + limit)
    }
}
