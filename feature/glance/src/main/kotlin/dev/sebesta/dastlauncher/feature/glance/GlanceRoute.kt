package dev.sebesta.dastlauncher.feature.glance

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * The header with its view model: what home places at the top of its home layer.
 *
 * The calendar permission is asked for from here, and only when the prompt was tapped: only a screen can show the
 * system dialog. Returning to the screen re-reads the permission, which the user can grant or take away in the
 * device settings meanwhile. A long-press opens the glance / home menu sheet.
 */
@Composable
fun GlanceRoute(modifier: Modifier = Modifier, viewModel: GlanceViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val host = LocalGlanceHomeMenuHost.current
    val permissionRequest = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        viewModel.onEvent(GlanceEvent.CalendarPermissionAnswered(granted))
    }
    LaunchedEffect(state.calendarPermissionToAsk) {
        if (state.calendarPermissionToAsk) permissionRequest.launch(CalendarAccess.PERMISSION)
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.onEvent(GlanceEvent.Resumed) }
    GlanceHeader(state = state, onEvent = { viewModel.onEvent(it) }, modifier = modifier)
    if (state.menuOpen) {
        GlanceHomeMenuSheet(
            state = state.menu,
            onEvent = { viewModel.onEvent(it) },
            host = host,
            onDismiss = { viewModel.onEvent(GlanceEvent.MenuDismissed) },
        )
    }
}
