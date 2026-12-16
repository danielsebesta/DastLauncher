package dev.sebesta.dastlauncher.feature.home.rail

import dev.sebesta.dastlauncher.core.model.ThumbSide
import kotlin.math.max
import kotlin.math.min

/**
 * Where the rail and its touch strip are in the window, in pixels.
 *
 * @property leftInset the system bar or display cutout on the window's left edge, which the rail keeps clear of.
 * @property rightInset the same on the right edge. Landscape with three-button navigation puts one of them there.
 */
internal data class RailLayout(
    val windowWidth: Float,
    val geometry: RailGeometry,
    val strip: PxRect,
    val thumbSide: ThumbSide,
    val leftInset: Float = 0f,
    val rightInset: Float = 0f,
) {
    /** The window's left edge past the system inset: the first pixel a row or the rail may use. */
    val safeLeft: Float get() = leftInset

    /** The window's right edge before the system inset: one past the last usable pixel. */
    val safeRight: Float get() = windowWidth - rightInset

    /** How much window is left between the two system bars. */
    val safeWidth: Float get() = (safeRight - safeLeft).coerceAtLeast(0f)

    /** Distance from the thumb-side safe edge, so the wave and the bubble never reach into a system bar. */
    fun edgeDistance(x: Float): Float = if (thumbSide == ThumbSide.Right) safeRight - x else x - safeLeft

    /** Distance the finger is inside the strip's inner edge, zero while it is within the strip. */
    fun inwardBeyondStrip(x: Float): Float = max(0f, edgeDistance(x) - strip.width)

    companion object {
        /**
         * The rail spans from [railTop], the top of the favourites, to [columnBottom] in equal slots (home and rail
         * spec rule 21). With few entries the slots stop at [maxPitch] and the rail sits at [columnBottom], in the
         * thumb zone above the action button; with so many that [minPitch] applies it likewise grows upward from
         * [columnBottom]. Only an uncapped count fills the whole span.
         *
         * The strip is flush with the thumb side's safe edge: the window edge less [leftInset] or [rightInset], so a
         * landscape navigation bar or display cutout never sits under the glyphs (see [safeLeft], [safeRight]).
         *
         * [glyphHeight] is the tallest glyph drawn. When a slot is shorter than it, as at the minimum pitch in
         * landscape, the last glyph would reach past [columnBottom] into the Dast Button's clearance, so the rail moves
         * up by the overhang (night lane, bug 5).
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
            leftInset: Float = 0f,
            rightInset: Float = 0f,
            glyphHeight: Float = 0f,
        ): RailLayout {
            val count = max(entryCount, 1)
            val span = max(columnBottom - railTop, 0f)
            val pitch = (span / count).coerceIn(minPitch, maxPitch)
            val end = columnBottom - max(0f, (glyphHeight - pitch) / 2)
            val top = if (pitch >= maxPitch) {
                end - pitch * count
            } else {
                min(railTop, end - pitch * count)
            }
            val geometry = RailGeometry(top, pitch, entryCount)
            val bottom = top + pitch * count
            val flush = if (thumbSide == ThumbSide.Right) windowWidth - rightInset - stripWidth else leftInset
            val left = flush.coerceAtLeast(leftInset)
            val strip = PxRect(left, top - pitch / 2, left + stripWidth, bottom + pitch / 2)
            return RailLayout(windowWidth, geometry, strip, thumbSide, leftInset, rightInset)
        }
    }
}
