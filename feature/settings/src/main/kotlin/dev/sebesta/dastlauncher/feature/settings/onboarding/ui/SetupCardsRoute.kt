package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * The setup cards with their view model, for home's leading slot.
 *
 * @param onOpenSettings a card's action was tapped: the host opens the settings activity (the section it
 *   names lives there); dismissals are handled here and persisted.
 */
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
    SetupCardsScreen(
        state = state,
        onEvent = { event ->
            if (event is SetupCardsEvent.OpenRequested) {
                onOpenSettings(event.card)
            } else {
                viewModel.onEvent(event)
            }
        },
        modifier = modifier,
    )
}
