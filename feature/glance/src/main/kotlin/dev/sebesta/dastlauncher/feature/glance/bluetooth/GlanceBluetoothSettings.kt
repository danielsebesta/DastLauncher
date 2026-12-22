package dev.sebesta.dastlauncher.feature.glance.bluetooth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import dev.sebesta.dastlauncher.feature.glance.GlanceEvent
import dev.sebesta.dastlauncher.feature.glance.GlanceUiState

@Composable
fun GlanceBluetoothSettings(state: GlanceUiState, onEvent: (GlanceEvent) -> Unit) {
    val currentOnEvent by rememberUpdatedState(onEvent)
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { currentOnEvent(GlanceEvent.Resumed) }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { currentOnEvent(GlanceEvent.Stopped) }
    BluetoothPermissionEffect(state.bluetoothPermissionToAsk, onEvent)
    if (state.bluetoothSheetOpen) {
        BluetoothDeviceSheet(
            state = state.bluetooth,
            onEvent = { onEvent(it.toGlanceEvent()) },
            onDismiss = { onEvent(GlanceEvent.BluetoothSheetClosed) },
        )
    }
}
