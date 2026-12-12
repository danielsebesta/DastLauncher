package dev.sebesta.dastlauncher.feature.home.rail

import dev.sebesta.dastlauncher.feature.home.data.ThumbSide
import kotlin.math.max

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
        /** The column is at most about this share of the usable height (home and rail spec rule 21). */
        const val HEIGHT_SHARE = 0.62f

        fun compute(
            windowWidth: Float,
            usableHeight: Float,
            columnBottom: Float,
            entryCount: Int,
            stripWidth: Float,
            minPitch: Float,
            maxPitch: Float,
            thumbSide: ThumbSide,
        ): RailLayout {
            val count = max(entryCount, 1)
            val pitch = (HEIGHT_SHARE * usableHeight / count).coerceIn(minPitch, maxPitch)
            val top = columnBottom - pitch * count
            val geometry = RailGeometry(top, pitch, entryCount)
            val left = if (thumbSide == ThumbSide.Right) windowWidth - stripWidth else 0f
            val strip = PxRect(left, top - pitch / 2, left + stripWidth, columnBottom + pitch / 2)
            return RailLayout(windowWidth, geometry, strip, thumbSide)
        }
    }
}
