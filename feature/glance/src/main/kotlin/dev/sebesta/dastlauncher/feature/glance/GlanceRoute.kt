package dev.sebesta.dastlauncher.feature.glance

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.sebesta.dastlauncher.feature.glance.summary.NotificationSummaryEvent
import dev.sebesta.dastlauncher.feature.glance.summary.NotificationSummarySheet
import dev.sebesta.dastlauncher.feature.glance.summary.NotificationSummaryViewModel

/**
 * The header with its view model: what home places at the top of its home layer.
 *
 * The calendar permission is asked for from here, and only when the prompt was tapped: only a screen can show the
 * system dialog. Returning to the screen re-reads the permission, which the user can grant or take away in the
 * device settings meanwhile. A long-press opens the glance / home menu sheet, whose "Notification summary" row opens
 * the summary sheet.
 *
 * @param clockReplacement drawn in the clock's place while a widget replaces it (parity W3); null keeps the clock.
 */
@Composable
fun GlanceRoute(
    modifier: Modifier = Modifier,
    viewModel: GlanceViewModel = hiltViewModel(),
    summaryViewModel: NotificationSummaryViewModel = hiltViewModel(),
    clockReplacement: (@Composable () -> Unit)? = null,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val summary by summaryViewModel.uiState.collectAsStateWithLifecycle()
    val host = LocalGlanceHomeMenuHost.current
    val permissionRequest = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        viewModel.onEvent(GlanceEvent.CalendarPermissionAnswered(granted))
    }
    LaunchedEffect(state.calendarPermissionToAsk) {
        if (state.calendarPermissionToAsk) permissionRequest.launch(CalendarAccess.PERMISSION)
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.onEvent(GlanceEvent.Resumed)
        // Coming back from the system's access page shows the summary's list at once.
        summaryViewModel.onEvent(NotificationSummaryEvent.Resumed)
    }
    // Read through updated states, so the handler stays one instance: the state changes every minute with the clock,
    // and a new handler then recomposed the date and the slot along with the clock.
    val currentState by rememberUpdatedState(state)
    val currentHost by rememberUpdatedState(host)
    val onEvent: (GlanceEvent) -> Unit = remember(viewModel) {
        { event ->
            // Search and Lock screen belong to the home surface around the header; app intents stay here.
            val tapAction = when (event) {
                GlanceEvent.ClockTapped -> currentState.clockTapAction
                GlanceEvent.DateTapped -> currentState.dateTapAction
                else -> null
            }
            when (tapAction) {
                GlanceTapAction.Nothing -> Unit
                GlanceTapAction.OpenSearch -> currentHost.onOpenSearch()
                GlanceTapAction.LockScreen -> currentHost.onLockScreen()
                else -> viewModel.onEvent(event)
            }
        }
    }
    GlanceHeader(
        state = state,
        onEvent = onEvent,
        modifier = modifier,
        clockReplacement = clockReplacement,
    )
    val sheetDirection = host.sheetLayoutDirection ?: LocalLayoutDirection.current
    CompositionLocalProvider(LocalLayoutDirection provides sheetDirection) {
        if (state.menuOpen) {
            GlanceHomeMenuSheet(
                state = state.menu,
                onEvent = { viewModel.onEvent(it) },
                host = host,
                onDismiss = { viewModel.onEvent(GlanceEvent.MenuDismissed) },
                onOpenNotificationSummary = { summaryViewModel.onEvent(NotificationSummaryEvent.Opened) },
            )
        }
        if (summary.open) {
            NotificationSummarySheet(state = summary, onEvent = summaryViewModel::onEvent)
        }
    }
}
