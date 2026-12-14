package dev.sebesta.dastlauncher.feature.home.ui

import kotlin.math.min

/**
 * How far the clock and favourites may be moved from their default place in this window, in pixels, positive down.
 * [min] is never above 0 and [max] never below it, so the default place is always allowed.
 */
internal data class BlockOffsetRange(val min: Float, val max: Float) {
    fun clamp(offset: Float): Float = offset.coerceIn(min, max)

    companion object {
        /**
         * Up until the header is [topGap] under the status bar; down until the header's top reaches [maxTopShare] of
         * the window, or sooner when less than [minRoom] would be left for the favourites above the bottom zone.
         */
        fun of(
            windowHeight: Float,
            topInset: Float,
            headerMargin: Float,
            topGap: Float,
            topLine: Float,
            bottomClearance: Float,
            minRoom: Float,
            maxTopShare: Float,
        ): BlockOffsetRange {
            val toShare = windowHeight * maxTopShare - (topInset + headerMargin)
            val toRoom = windowHeight - bottomClearance - minRoom - topLine
            return BlockOffsetRange(
                min = -(headerMargin - topGap).coerceAtLeast(0f),
                max = min(toShare, toRoom).coerceAtLeast(0f),
            )
        }
    }
}
