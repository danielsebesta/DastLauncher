package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.IntSize
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.mediacard.MediaCard
import dev.sebesta.dastlauncher.feature.mediacard.MediaCardEvent
import dev.sebesta.dastlauncher.feature.mediacard.MusicAppSuggestionCard

internal fun leadingCard(
    state: HomeUiState.Ready,
    gestures: HomeGestures,
    onEvent: (HomeEvent) -> Unit,
    tracked: Boolean = true,
): @Composable () -> Unit = {
    Column {
        state.mediaCard?.let { card ->
            MediaCard(
                state = card.toCardState(),
                onEvent = { action ->
                    val bounds = if (action == MediaCardEvent.OpenSession) gestures.mediaCardBounds() else null
                    onEvent(HomeEvent.MediaCardAction(action, bounds))
                },
                modifier = if (tracked) {
                    Modifier.onGloballyPositioned { gestures.mediaCard = it }
                } else {
                    Modifier
                },
            )
        }
        MusicAppSuggestionCard(
            suggestion = state.musicSuggestion,
            onEvent = { event -> onEvent(HomeEvent.MusicSuggestionEvent(event)) },
        )
        NotHomeCardSlot(shown = state.showNotHomeCard, onEvent = onEvent)
    }
}

@Composable
private fun ColumnScope.NotHomeCardSlot(shown: Boolean, onEvent: (HomeEvent) -> Unit) {
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<IntSize>()
    AnimatedVisibility(
        visible = shown,
        enter = fadeIn(effects) + expandVertically(spatial),
        exit = fadeOut(effects) + shrinkVertically(spatial),
    ) {
        NotHomeCard(
            onSetAsHome = { onEvent(HomeEvent.SetAsHomeRequested) },
            onDismiss = { onEvent(HomeEvent.NotHomeCardDismissed) },
        )
    }
}
