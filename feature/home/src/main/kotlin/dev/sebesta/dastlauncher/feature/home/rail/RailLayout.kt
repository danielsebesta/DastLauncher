package dev.sebesta.dastlauncher.feature.home.rail

import dev.sebesta.dastlauncher.core.model.ThumbSide
import kotlin.math.max
import kotlin.math.min

/** Where the rail and its touch strip are in the window, in pixels. */
internal data class RailLayout(
    val windowWidth: Float,
    val geometry: RailGeometry,
    val strip: PxRect,
    val thumbSide: ThumbSide,
) {
    /** Distance from the thumb-side screen edge. */
    fun edgeDistance(x: Float): Float = if (thumbSide == ThumbSide.Right) windowWidth - x else x

    /** Distance the finger is inside the strip's inner edge, zero while it is within the strip. */
    fun inwardBeyondStrip(x: Float): Float = max(0f, edgeDistance(x) - strip.width)

    companion object {
        /**
         * The rail spans from [railTop], the top of the favourites, to [columnBottom] in equal slots (home and rail
         * spec rule 21). With few entries the slots stop at [maxPitch] and the rail sits at [columnBottom], in the
         * thumb zone above the action button; with so many that [minPitch] applies it likewise grows upward from
         * [columnBottom]. Only an uncapped count fills the whole span.
         */
        fun compute(
            windowWidth: Float,
            railTop: Float,
            columnBottom: Float,
            entryCount: Int,
            stripWidth: Float,
            minPitch: Float,
            maxPitch: Float,
            thumbSide: ThumbSide,
        ): RailLayout {
            val count = max(entryCount, 1)
            val span = max(columnBottom - railTop, 0f)
            val pitch = (span / count).coerceIn(minPitch, maxPitch)
            val top = if (pitch >= maxPitch) {
                columnBottom - pitch * count
            } else {
                min(railTop, columnBottom - pitch * count)
            }
            val geometry = RailGeometry(top, pitch, entryCount)
            val bottom = top + pitch * count
            val left = if (thumbSide == ThumbSide.Right) windowWidth - stripWidth else 0f
            val strip = PxRect(left, top - pitch / 2, left + stripWidth, bottom + pitch / 2)
            return RailLayout(windowWidth, geometry, strip, thumbSide)
        }
    }
}
