package dev.sebesta.dastlauncher.feature.glance

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.glance.bluetooth.BluetoothAccessLine
import dev.sebesta.dastlauncher.feature.glance.bluetooth.BluetoothGlanceRow

@Composable
fun GlanceHeader(
    state: GlanceUiState,
    onEvent: (GlanceEvent) -> Unit,
    modifier: Modifier = Modifier,
    clockReplacement: (@Composable () -> Unit)? = null,
    dotMatrixSecondOverride: Int? = null,
    modeEnd: GlanceModeEnd? = null,
    onChangeMode: () -> Unit = {},
) {
    Column(
        modifier = modifier.padding(vertical = Spacing.ExtraSmall),
        horizontalAlignment = Alignment.Start,
    ) {
        val onLongPress = { onEvent(GlanceEvent.HeaderLongPressed) }
        GlanceClockAndDate(
            state,
            onEvent,
            onLongPress,
            clockReplacement,
            dotMatrixSecondOverride,
        )
        if (modeEnd != null) GlanceModeLine(modeEnd, onClick = onChangeMode, onLongClick = onLongPress)
        GlanceSlotLine(
            slot = state.event,
            onClick = { onEvent(GlanceEvent.EventTapped) },
            onLongClick = onLongPress,
        )
        GlanceSlotLine(
            slot = state.slot.takeIf { state.batteryBesideDate == null },
            onClick = { onEvent(GlanceEvent.SlotTapped) },
            onLongClick = onLongPress,
        )
        BluetoothGlanceRow(
            device = state.bluetoothDevice,
            onClick = { onEvent(GlanceEvent.BluetoothTapped) },
            onChoose = { onEvent(GlanceEvent.BluetoothSheetOpened) },
            onLongClick = onLongPress,
        )
        if (state.bluetoothAccessNeeded) {
            BluetoothAccessLine(
                onClick = { onEvent(GlanceEvent.BluetoothAccessRequested) },
                onLongClick = onLongPress,
            )
        }
    }
}
