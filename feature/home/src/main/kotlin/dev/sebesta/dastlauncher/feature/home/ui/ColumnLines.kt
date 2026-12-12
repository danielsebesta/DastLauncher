package dev.sebesta.dastlauncher.feature.home.ui

import kotlin.math.max

/** Where the column starts and how far below the favourites the list begins (spec rules 3 and 13). */
internal object ColumnLines {
    /**
     * The column's top line in window coordinates: [share] of the usable height below the status bar, or lower when the
     * header, with its gap, would not fit above it.
     */
    fun topLine(topInset: Float, usableHeight: Float, headerHeight: Float, headerGap: Float, share: Float): Float =
        topInset + max(usableHeight * share, if (headerHeight > 0f) headerHeight + headerGap else 0f)

    /**
     * The space between the last favourite and the first section. It is at least [minimum]; with favourites it is also
     * big enough that, with every favourite at most [rowPitch] tall, the first section starts at or below the window's
     * bottom edge, so the list does not show at rest. Rows are never shorter than the pitch, so this holds for taller
     * rows and for a card above the favourites too.
     */
    fun listGap(minimum: Float, windowHeight: Float, topLine: Float, favouriteCount: Int, rowPitch: Float): Float {
        if (favouriteCount == 0) return minimum
        return max(minimum, windowHeight - topLine - favouriteCount * rowPitch)
    }
}
