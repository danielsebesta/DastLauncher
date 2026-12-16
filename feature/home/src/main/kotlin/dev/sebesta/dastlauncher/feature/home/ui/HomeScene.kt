package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.rail.RailEntry

/** What the surface needs to draw: the state plus everything derived from it and from the window. */
internal class HomeScene(
    val state: HomeUiState.Ready,
    val metrics: HomeMetrics,
    val entries: List<RailEntry>,
    val gestures: HomeGestures,
    val column: HomeColumnState,
    val scrim: ListScrim,
)

/** How far the header has moved up with the column. */
internal fun HomeScene.headerShift(): Float = column.scrolledFromRest.coerceAtMost(metrics.topLine)

/** The header's opacity: it fades out over a row's height as the column scrolls, and under the list scrim. */
@Composable
internal fun HomeScene.headerAlpha(): () -> Float {
    val fadeDistance = with(LocalDensity.current) { Sizes.HomeRowMinHeight.toPx() }
    return { (1f - column.scrolledFromRest / fadeDistance).coerceIn(0f, 1f) * (1f - scrim.visible) }
}
