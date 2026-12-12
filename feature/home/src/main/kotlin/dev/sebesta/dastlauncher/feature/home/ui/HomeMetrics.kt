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
 * @property topLine where the column starts, in window coordinates: one third of the usable height below the status
 *   bar, or the header's bottom edge when that is lower (spec rule 3).
 */
internal class HomeMetrics(
    val layout: RailLayout,
    val usableHeight: Float,
    val topInset: Float,
    val bottomInset: Float,
    val topLine: Float,
) {
    val columnHeight: Float get() = (topInset + usableHeight - topLine).coerceAtLeast(0f)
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
        val layout = with(density) {
            RailLayout.compute(
                windowWidth = width,
                usableHeight = usableHeight,
                columnBottom = height - bottomInset - HomeTokens.RailBottomMargin.toPx(),
                entryCount = entryCount,
                stripWidth = stripWidth,
                minPitch = HomeTokens.MinPitch.toPx(),
                maxPitch = HomeTokens.MaxPitch.toPx(),
                thumbSide = thumbSide,
            )
        }
        val topLine = topInset + max(usableHeight * HomeTokens.TOP_LINE_SHARE, headerHeight.toFloat())
        HomeMetrics(layout, usableHeight, topInset, bottomInset, topLine)
    }
}
