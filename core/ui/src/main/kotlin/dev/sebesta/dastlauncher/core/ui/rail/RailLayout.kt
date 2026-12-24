package dev.sebesta.dastlauncher.core.ui.rail

import dev.sebesta.dastlauncher.core.model.RailSize
import dev.sebesta.dastlauncher.core.model.ThumbSide
import kotlin.math.max
import kotlin.math.min

data class RailLayout(
    val windowWidth: Float,
    val geometry: RailGeometry,
    val strip: PxRect,
    val thumbSide: ThumbSide,
    val leftInset: Float = 0f,
    val rightInset: Float = 0f,
    val room: RailRoom? = null,
    val size: RailSize = RailSize.Default,
    val usesDots: Boolean = true,
) {
    val safeLeft: Float get() = leftInset

    val safeRight: Float get() = windowWidth - rightInset

    val safeWidth: Float get() = (safeRight - safeLeft).coerceAtLeast(0f)

    fun edgeDistance(x: Float): Float = if (thumbSide == ThumbSide.Right) safeRight - x else x - safeLeft

    fun inwardBeyondStrip(x: Float): Float = max(0f, edgeDistance(x) - strip.width)

    companion object {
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
            topLimit: Float = Float.NEGATIVE_INFINITY,
            room: RailRoom? = null,
            size: RailSize = RailSize.Default,
            usesDots: Boolean = true,
        ): RailLayout {
            val count = max(entryCount, 1)
            val span = max(columnBottom - railTop, 0f)
            val fittingPitch = ((columnBottom - topLimit) / count).coerceAtLeast(1f)
            val pitch = (span / count).coerceIn(minPitch, maxPitch).coerceAtMost(fittingPitch)
            val end = columnBottom - max(0f, (glyphHeight - pitch) / 2)
            val top = if (pitch >= maxPitch) {
                end - pitch * count
            } else {
                min(railTop, end - pitch * count).coerceAtLeast(topLimit)
            }
            val geometry = RailGeometry(top, pitch, entryCount)
            val bottom = top + pitch * count
            val flush = if (thumbSide == ThumbSide.Right) windowWidth - rightInset - stripWidth else leftInset
            val left = flush.coerceAtLeast(leftInset)
            val strip = PxRect(left, top - pitch / 2, left + stripWidth, bottom + pitch / 2)
            return RailLayout(windowWidth, geometry, strip, thumbSide, leftInset, rightInset, room, size, usesDots)
        }
    }
}
