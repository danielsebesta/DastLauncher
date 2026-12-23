package dev.sebesta.dastlauncher.feature.glance

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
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
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (state.doNotDisturbOn) {
                DoNotDisturbItem(
                    onClick = { onEvent(GlanceEvent.DoNotDisturbTapped) },
                    onLongClick = onLongPress,
                )
            }
            GlanceSlotLine(
                slot = state.slot.takeIf { state.batteryBesideDate == null },
                onClick = { onEvent(GlanceEvent.SlotTapped) },
                onLongClick = onLongPress,
                modifier = Modifier.weight(1f, fill = false),
            )
        }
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

@Composable
private fun DoNotDisturbItem(onClick: () -> Unit, onLongClick: () -> Unit, modifier: Modifier = Modifier) {
    GlanceItem(
        tap = glanceTap(stringResource(R.string.glance_action_open_do_not_disturb), onClick, onLongClick),
        modifier = modifier,
        icon = rememberVectorPainter(Icons.Outlined.DarkMode),
        description = stringResource(R.string.glance_do_not_disturb_on),
    )
}
