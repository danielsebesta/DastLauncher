package dev.sebesta.dastlauncher.feature.glance

import android.Manifest
import android.os.Build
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
import dev.sebesta.dastlauncher.feature.glance.bluetooth.BluetoothDeviceSheet
import dev.sebesta.dastlauncher.feature.glance.bluetooth.BluetoothPickerEvent
import dev.sebesta.dastlauncher.feature.glance.summary.NotificationSummaryEvent
import dev.sebesta.dastlauncher.feature.glance.summary.NotificationSummarySheet
import dev.sebesta.dastlauncher.feature.glance.summary.NotificationSummaryUiState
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
    val actions = remember(viewModel, summaryViewModel) {
        GlanceRouteActions(
            onGlanceEvent = viewModel::onEvent,
            onSummaryEvent = summaryViewModel::onEvent,
            onBluetoothEvent = { viewModel.onEvent(it.toGlanceEvent()) },
            onBluetoothDismiss = { viewModel.onEvent(GlanceEvent.BluetoothSheetClosed) },
        )
    }
    GlancePermissionEffects(state, actions.onGlanceEvent)
    GlanceResumeEffects(actions.onGlanceEvent, actions.onSummaryEvent)
    val onEvent = rememberGlanceEventHandler(state, host, actions.onGlanceEvent)
    GlanceHeader(state = state, onEvent = onEvent, modifier = modifier, clockReplacement = clockReplacement)
    GlanceOverlays(state, summary, host, actions)
}

@Composable
private fun GlancePermissionEffects(state: GlanceUiState, onGlanceEvent: (GlanceEvent) -> Unit) {
    val permissionRequest = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        onGlanceEvent(GlanceEvent.CalendarPermissionAnswered(granted))
    }
    LaunchedEffect(state.calendarPermissionToAsk) {
        if (state.calendarPermissionToAsk) permissionRequest.launch(CalendarAccess.PERMISSION)
    }
    val bluetoothPermissionRequest = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        onGlanceEvent(GlanceEvent.BluetoothPermissionAnswered(granted))
    }
    LaunchedEffect(state.bluetoothPermissionToAsk) {
        // BLUETOOTH_CONNECT exists from Android 12; below that there is nothing to ask for.
        if (state.bluetoothPermissionToAsk && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            bluetoothPermissionRequest.launch(Manifest.permission.BLUETOOTH_CONNECT)
        }
    }
}

@Composable
private fun GlanceResumeEffects(
    onGlanceEvent: (GlanceEvent) -> Unit,
    onSummaryEvent: (NotificationSummaryEvent) -> Unit,
) {
    val currentOnGlanceEvent by rememberUpdatedState(onGlanceEvent)
    val currentOnSummaryEvent by rememberUpdatedState(onSummaryEvent)
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        currentOnGlanceEvent(GlanceEvent.Resumed)
        // Coming back from the system's access page shows the summary's list at once.
        currentOnSummaryEvent(NotificationSummaryEvent.Resumed)
    }
}

@Composable
private fun rememberGlanceEventHandler(
    state: GlanceUiState,
    host: GlanceHomeMenuHost,
    onGlanceEvent: (GlanceEvent) -> Unit,
): (GlanceEvent) -> Unit {
    // Read through updated states, so the handler stays one instance: the state changes every minute with the clock,
    // and a new handler then recomposed the date and the slot along with the clock.
    val currentState by rememberUpdatedState(state)
    val currentHost by rememberUpdatedState(host)
    return remember(onGlanceEvent) {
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
                else -> onGlanceEvent(event)
            }
        }
    }
}

@Composable
private fun GlanceOverlays(
    state: GlanceUiState,
    summary: NotificationSummaryUiState,
    host: GlanceHomeMenuHost,
    actions: GlanceRouteActions,
) {
    val sheetDirection = host.sheetLayoutDirection ?: LocalLayoutDirection.current
    CompositionLocalProvider(LocalLayoutDirection provides sheetDirection) {
        if (state.menuOpen) {
            GlanceHomeMenuSheet(
                state = state.menu,
                onEvent = actions.onGlanceEvent,
                host = host,
                onDismiss = { actions.onGlanceEvent(GlanceEvent.MenuDismissed) },
                onOpenNotificationSummary = { actions.onSummaryEvent(NotificationSummaryEvent.Opened) },
            )
        }
        if (summary.open) {
            NotificationSummarySheet(state = summary, onEvent = actions.onSummaryEvent)
        }
        if (state.bluetoothSheetOpen) {
            BluetoothDeviceSheet(
                devices = state.bluetoothDevices,
                pinnedAddress = state.bluetoothPinnedAddress,
                permissionGranted = state.bluetoothPermissionGranted,
                onEvent = actions.onBluetoothEvent,
                onDismiss = actions.onBluetoothDismiss,
            )
        }
    }
}

private data class GlanceRouteActions(
    val onGlanceEvent: (GlanceEvent) -> Unit,
    val onSummaryEvent: (NotificationSummaryEvent) -> Unit,
    val onBluetoothEvent: (BluetoothPickerEvent) -> Unit,
    val onBluetoothDismiss: () -> Unit,
)

private fun BluetoothPickerEvent.toGlanceEvent(): GlanceEvent = when (this) {
    is BluetoothPickerEvent.Pinned -> GlanceEvent.BluetoothDevicePinned(address)
    is BluetoothPickerEvent.OverrideSaved -> GlanceEvent.BluetoothOverrideSaved(address, override)
}
