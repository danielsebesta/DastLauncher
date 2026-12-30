package dev.sebesta.dastlauncher.feature.settings.iconcoverage

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
internal fun IconCoverageRoute(viewModel: IconCoverageViewModel, modifier: Modifier = Modifier) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    IconCoverageScreen(
        state = state,
        onEvent = viewModel::onEvent,
        loadImage = viewModel::loadImage,
        modifier = modifier,
    )
}
