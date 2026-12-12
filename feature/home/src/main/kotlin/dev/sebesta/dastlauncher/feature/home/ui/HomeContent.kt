package dev.sebesta.dastlauncher.feature.home.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.LayoutDirection
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.rail.railEntries

/**
 * The ready home: the header zone, the column, the rail, the bubble and the touch arbiter that ties them together.
 *
 * @param header the glance header, drawn at the top of the header zone; it takes no height while empty.
 */
@Composable
internal fun HomeContent(
    state: HomeUiState.Ready,
    onEvent: (HomeEvent) -> Unit,
    modifier: Modifier = Modifier,
    header: @Composable () -> Unit = {},
) {
    val reducedMotion by rememberReducedMotion()
    val currentOnEvent by rememberUpdatedState(onEvent)
    val entries = remember(state.sections) { railEntries(state.sections) }
    val itemIndexes = remember(state.showNotHomeCard, state.favouriteItems.size, state.sections) {
        entryItemIndexes(
            leadingItems = if (state.showNotHomeCard) 1 else 0,
            state.favouriteItems.size,
            state.sections,
        )
    }
    val column = rememberHomeColumnState(state, itemIndexes, reducedMotion)
    var headerHeight by remember { mutableIntStateOf(0) }
    BackHandler(enabled = !column.atRest) { column.returnToRest() }
    // The view model reads the column's rest state for the Home-press rule and its settle (gestures rule 13).
    LaunchedEffect(column.atRest) { currentOnEvent(HomeEvent.ColumnAtRestChanged(column.atRest)) }

    BoxWithConstraints(
        modifier
            .fillMaxSize()
            // Exposes the test tags in [HomeTestTags] as resource IDs, which is how UiAutomator reaches the rail
            // and the app list. Set once, high in the hierarchy, as the interoperability guide asks.
            .semantics { testTagsAsResourceId = true },
    ) {
        val metrics = rememberHomeMetrics(
            width = constraints.maxWidth.toFloat(),
            height = constraints.maxHeight.toFloat(),
            entryCount = entries.size,
            preferences = state.preferences,
            headerHeight = headerHeight,
        )
        val gestures = rememberHomeGestures(state, metrics, entries, column, reducedMotion) { currentOnEvent(it) }
        // The thumb side is a physical edge, so the surface is laid out left to right whatever the language is. Text in
        // the rows still follows its own script (home and rail spec rules 6, 24 and 38).
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            HomeSurface(
                scene = HomeScene(state, metrics, entries, gestures, column),
                header = header,
                onHeaderHeight = { headerHeight = it },
                onEvent = onEvent,
            )
        }
    }
}
