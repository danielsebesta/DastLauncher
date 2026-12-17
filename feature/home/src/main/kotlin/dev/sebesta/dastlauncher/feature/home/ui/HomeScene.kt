package dev.sebesta.dastlauncher.feature.home.ui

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

/** Whether the header is still on screen: it scrolls away with the column and is gone once it has left. */
internal fun HomeScene.headerOnScreen(): Boolean = column.scrolledFromRest < metrics.topLine

/** The header's opacity: full while it scrolls, and gone under the list scrim. */
internal fun HomeScene.headerAlpha(): Float = if (headerOnScreen()) 1f - scrim.visible else 0f
