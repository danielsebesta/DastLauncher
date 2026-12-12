package dev.sebesta.dastlauncher.feature.home.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.list.ListLayerState
import dev.sebesta.dastlauncher.feature.home.rail.railEntries

/** The ready home: both layers, the rail, the bubble and the touch arbiter that ties them together. */
@Composable
internal fun HomeContent(
    state: HomeUiState.Ready,
    onEvent: (HomeEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val reducedMotion by rememberReducedMotion()
    val currentOnEvent by rememberUpdatedState(onEvent)
    val entries = remember(state.sections) { railEntries(state.sections) }
    val presentation = rememberListLayerPresentation(state, reducedMotion)
    BackHandler(enabled = state.layer != ListLayerState.Home) { onEvent(HomeEvent.ListClosed) }

    BoxWithConstraints(modifier.fillMaxSize()) {
        val metrics = rememberHomeMetrics(
            width = constraints.maxWidth.toFloat(),
            height = constraints.maxHeight.toFloat(),
            entryCount = entries.size,
            preferences = state.preferences,
        )
        val gestures = rememberHomeGestures(state, metrics, entries, presentation, reducedMotion) {
            currentOnEvent(it)
        }
        HomeLayers(HomeScene(state, metrics, entries, gestures, presentation), onEvent)
    }
}
