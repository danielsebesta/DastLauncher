package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.sebesta.dastlauncher.core.ui.firstframe.FirstFrameReadyWhen

@Composable
fun SetupCardsRoute(
    onOpenSettings: (SetupCard) -> Unit,
    modifier: Modifier = Modifier,
) {
    SetupCardsRoute(onOpenSettings = onOpenSettings, viewModel = hiltViewModel(), modifier = modifier)
}

@Composable
private fun SetupCardsRoute(
    onOpenSettings: (SetupCard) -> Unit,
    viewModel: SetupCardsViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    FirstFrameReadyWhen(state.loaded)
    SetupCardsScreen(
        state = state,
        onEvent = { event ->
            if (event is SetupCardsEvent.OpenRequested) {
                onOpenSettings(event.card)
                viewModel.onEvent(SetupCardsEvent.Dismissed(event.card))
            } else {
                viewModel.onEvent(event)
            }
        },
        modifier = modifier,
    )
}
