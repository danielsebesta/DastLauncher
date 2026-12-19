package dev.sebesta.dastlauncher.feature.home.ui

internal object ColumnLines {
    fun topLine(topInset: Float, headerMargin: Float, headerHeight: Float, headerGap: Float): Float =
        topInset + headerMargin + if (headerHeight > 0f) headerHeight + headerGap else 0f
}
