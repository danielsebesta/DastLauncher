package dev.sebesta.dastlauncher.feature.home

import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.core.util.Consumer
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/** Home with its view model: the entry point the app shows while DastLauncher is the home app. */
@Composable
fun HomeRoute(viewModel: HomeViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_START) { viewModel.onEvent(HomeEvent.Started) }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { viewModel.onEvent(HomeEvent.Stopped) }

    val activity = LocalActivity.current as? ComponentActivity
    DisposableEffect(activity) {
        // Pressing Home while home is open delivers a new intent to the single-task activity.
        val listener = Consumer<Intent> { intent ->
            if (intent.hasCategory(Intent.CATEGORY_HOME)) viewModel.onEvent(HomeEvent.ListClosed)
        }
        activity?.addOnNewIntentListener(listener)
        onDispose { activity?.removeOnNewIntentListener(listener) }
    }

    HomeScreen(state = uiState, onEvent = viewModel::onEvent)
}
