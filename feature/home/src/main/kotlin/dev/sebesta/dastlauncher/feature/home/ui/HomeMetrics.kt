package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.mandatorySystemGestures
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import dev.sebesta.dastlauncher.feature.home.rail.RailLayout
import kotlin.math.max

/**
 * The window measurements the column and the rail share, in pixels.
 *
 * @property topLine where the favourites start, in window coordinates: 45 % of the usable height below the status bar,
 *   or lower when the header does not fit above it (spec rule 3).
 */
internal class HomeMetrics(
    val layout: RailLayout,
    val windowHeight: Float,
    val usableHeight: Float,
    val topInset: Float,
    val bottomInset: Float,
    val topLine: Float,
    val searchClearance: Float,
) {
    /** Where the scrolling column's top edge is: under the status bar and the search button's row. */
    val columnStart: Float get() = topInset + searchClearance

    val columnHeight: Float get() = (windowHeight - topLine).coerceAtLeast(0f)
}

@Composable
internal fun rememberHomeMetrics(
    width: Float,
    height: Float,
    entryCount: Int,
    preferences: HomePreferences,
    headerHeight: Int,
): HomeMetrics {
    val density = LocalDensity.current
    val topInset = WindowInsets.safeDrawing.getTop(density).toFloat()
    val bottomInset = max(
        WindowInsets.safeDrawing.getBottom(density),
        WindowInsets.mandatorySystemGestures.getBottom(density),
    ).toFloat()
    val stripWidth = with(density) { preferences.stripWidthDp.dp.toPx() }
    val thumbSide = preferences.thumbSide
    return remember(width, height, topInset, bottomInset, entryCount, stripWidth, thumbSide, headerHeight, density) {
        val usableHeight = (height - topInset - bottomInset).coerceAtLeast(0f)
        val topLine = with(density) {
            ColumnLines.topLine(
                topInset = topInset,
                usableHeight = usableHeight,
                headerHeight = headerHeight.toFloat(),
                headerGap = HomeTokens.HeaderGap.toPx(),
                share = HomeTokens.TOP_LINE_SHARE,
            )
        }
        val layout = with(density) {
            RailLayout.compute(
                windowWidth = width,
                railTop = topLine,
                columnBottom = height - bottomInset - HomeTokens.RailBottomMargin.toPx(),
                entryCount = entryCount,
                stripWidth = stripWidth,
                minPitch = HomeTokens.MinPitch.toPx(),
                maxPitch = HomeTokens.MaxPitch.toPx(),
                thumbSide = thumbSide,
            )
        }
        val searchClearance = with(density) { HomeTokens.SearchClearance.toPx() }
        HomeMetrics(layout, height, usableHeight, topInset, bottomInset, topLine, searchClearance)
    }
}
