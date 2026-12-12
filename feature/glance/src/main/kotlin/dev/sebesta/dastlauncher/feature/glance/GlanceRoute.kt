package dev.sebesta.dastlauncher.feature.glance

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/** The header with its view model: what home places at the top of its home layer. */
@Composable
fun GlanceRoute(modifier: Modifier = Modifier, viewModel: GlanceViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    GlanceHeader(state = state, onEvent = { viewModel.onEvent(it) }, modifier = modifier)
}
