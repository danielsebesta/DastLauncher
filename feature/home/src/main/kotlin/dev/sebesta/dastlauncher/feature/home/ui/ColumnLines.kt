package dev.sebesta.dastlauncher.feature.home.ui

/** Where the column's top line is (spec rule 3, design brief section 1). */
internal object ColumnLines {
    /**
     * The column's top line in window coordinates: [headerGap] under the measured header, whatever it holds, so the
     * content stacks from the header down. The header starts [headerMargin] under the status bar; with no header
     * height the column starts there itself.
     */
    fun topLine(topInset: Float, headerMargin: Float, headerHeight: Float, headerGap: Float): Float =
        topInset + headerMargin + if (headerHeight > 0f) headerHeight + headerGap else 0f
}
