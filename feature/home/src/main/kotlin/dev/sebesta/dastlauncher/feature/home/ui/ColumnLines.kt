package dev.sebesta.dastlauncher.feature.home.ui

import kotlin.math.max

/** Where the column's top line is (spec rule 3, design brief section 1). */
internal object ColumnLines {
    /**
     * The column's top line in window coordinates: [share] of the usable height below the status bar, or lower when the
     * header, with its gap, would not fit above it. [headerHeight] includes the header's margin under the status bar.
     */
    fun topLine(topInset: Float, usableHeight: Float, headerHeight: Float, headerGap: Float, share: Float): Float =
        topInset + max(usableHeight * share, if (headerHeight > 0f) headerHeight + headerGap else 0f)
}
