package dev.sebesta.dastlauncher.feature.home.ui

import kotlin.math.min

internal data class BlockOffsetRange(val min: Float, val max: Float) {
    fun clamp(offset: Float): Float = offset.coerceIn(min, max)

    companion object {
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
