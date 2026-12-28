package dev.sebesta.dastlauncher.core.ui.rail

import androidx.compose.ui.util.lerp
import dev.sebesta.dastlauncher.core.model.RailLook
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
    val look: RailLook = RailLook(),
) {
    val safeLeft: Float get() = leftInset

    val safeRight: Float get() = windowWidth - rightInset

    val safeWidth: Float get() = (safeRight - safeLeft).coerceAtLeast(0f)

    fun edgeDistance(x: Float): Float = if (thumbSide == ThumbSide.Right) safeRight - x else x - safeLeft

    fun inwardBeyondStrip(x: Float): Float = max(0f, edgeDistance(x) - strip.width)

    fun mirrored(): RailLayout {
        val side = if (thumbSide == ThumbSide.Right) ThumbSide.Left else ThumbSide.Right
        val flush = if (side == ThumbSide.Right) safeRight - strip.width else safeLeft
        val left = flush.coerceAtLeast(safeLeft)
        return copy(thumbSide = side, strip = PxRect(left, strip.top, left + strip.width, strip.bottom))
    }

    fun reachesFromOtherSide(x: Float, y: Float, reach: Float): Boolean {
        val other = mirrored()
        return y >= strip.top && y < strip.bottom && x >= safeLeft && x < safeRight && other.edgeDistance(x) < reach
    }

    fun inside(width: Float, top: Float, entryCount: Int = geometry.count): RailLayout {
        val left = if (thumbSide == ThumbSide.Right) width - strip.width else 0f
        return copy(
            windowWidth = width,
            geometry = geometry.copy(top = geometry.top - top, count = entryCount),
            strip = PxRect(left, strip.top - top, left + strip.width, strip.bottom - top),
            leftInset = 0f,
            rightInset = 0f,
        )
    }

    companion object {
        fun compute(
            windowWidth: Float,
            top: Float,
            bottom: Float,
            entryCount: Int,
            stripWidth: Float,
            closestPitch: Float,
            widestPitch: Float,
            thumbSide: ThumbSide,
            leftInset: Float = 0f,
            rightInset: Float = 0f,
            look: RailLook = RailLook(),
        ): RailLayout {
            val count = max(entryCount, 1)
            val full = ((bottom - top) / count).coerceIn(1f, widestPitch)
            val pitch = lerp(
                min(closestPitch, full),
                full,
                look.spacingPercent / RailLook.FULL_SPACING_PERCENT.toFloat(),
            )
            val geometry = RailGeometry(bottom - pitch * count, pitch, entryCount)
            val flush = if (thumbSide == ThumbSide.Right) windowWidth - rightInset - stripWidth else leftInset
            val left = flush.coerceAtLeast(leftInset)
            val strip = PxRect(left, geometry.top - pitch / 2, left + stripWidth, bottom + pitch / 2)
            return RailLayout(windowWidth, geometry, strip, thumbSide, leftInset, rightInset, look)
        }
    }
}
