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
