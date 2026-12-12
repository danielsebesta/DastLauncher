package dev.sebesta.dastlauncher.feature.home

import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.core.util.Consumer
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.sebesta.dastlauncher.core.ui.rememberHomeRoleRequest

/**
 * Home with its view model: the entry point the app shows while DastLauncher is the home app.
 *
 * @param onOpenSearch called when the user asks for search: a swipe up on empty space, the search button or the
 *   "Search" action. The host decides how search is shown.
 * @param header the glance header, drawn in the header zone above the column; it takes no height while empty.
 */
@Composable
fun HomeRoute(
    onOpenSearch: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
    header: @Composable () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_START) { viewModel.onEvent(HomeEvent.Started) }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { viewModel.onEvent(HomeEvent.Stopped) }

    val activity = LocalActivity.current as? ComponentActivity
    DisposableEffect(activity) {
        // Pressing Home while home is open delivers a new intent to the single-task activity.
        val listener = Consumer<Intent> { intent ->
            if (intent.hasCategory(Intent.CATEGORY_HOME)) viewModel.onEvent(HomeEvent.HomePressed)
        }
        activity?.addOnNewIntentListener(listener)
        onDispose { activity?.removeOnNewIntentListener(listener) }
    }

    val currentOnOpenSearch by rememberUpdatedState(onOpenSearch)
    val requestHomeRole = rememberHomeRoleRequest()
    HomeScreen(
        state = uiState,
        onEvent = { event ->
            when (event) {
                HomeEvent.OpenSearchRequested -> currentOnOpenSearch()
                HomeEvent.SetAsHomeRequested -> requestHomeRole()
                else -> viewModel.onEvent(event)
            }
        },
        modifier = modifier,
        header = header,
    )
}
