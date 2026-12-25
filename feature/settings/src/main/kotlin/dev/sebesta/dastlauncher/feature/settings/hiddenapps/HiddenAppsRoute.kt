package dev.sebesta.dastlauncher.feature.settings.hiddenapps

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
internal fun HiddenAppsRoute(viewModel: HiddenAppsViewModel, modifier: Modifier = Modifier) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HiddenAppsScreen(state = state, onEvent = viewModel::onEvent, modifier = modifier)
}
