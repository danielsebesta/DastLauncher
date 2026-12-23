package dev.sebesta.dastlauncher.feature.glance.bluetooth

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.SegmentedCardGroup
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsSwitchRow
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsValueRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.glance.R

@Composable
internal fun BluetoothStatusRows(state: BluetoothSheetState, onEvent: (BluetoothPickerEvent) -> Unit) {
    SegmentedCardGroup {
        item {
            SettingsSwitchRow(
                title = stringResource(R.string.glance_bluetooth_show_on_home),
                checked = state.enabled,
                onCheckedChange = { onEvent(BluetoothPickerEvent.EnabledChanged(it)) },
            )
        }
        if (state.enabled && state.access != BluetoothAccess.Granted) {
            item { AccessRow(state.access, onEvent) }
        } else if (state.enabled && !state.adapterOn) {
            item {
                SettingsValueRow(
                    title = stringResource(R.string.glance_bluetooth_radio),
                    value = stringResource(R.string.glance_bluetooth_off),
                    onClick = { onEvent(BluetoothPickerEvent.SettingsRequested) },
                )
            }
        }
    }
}

@Composable
private fun AccessRow(access: BluetoothAccess, onEvent: (BluetoothPickerEvent) -> Unit) {
    val blocked = access == BluetoothAccess.Blocked
    SettingsNavigationRow(
        title = stringResource(R.string.glance_bluetooth_access),
        summary = stringResource(
            if (blocked) R.string.glance_bluetooth_access_blocked else R.string.glance_bluetooth_access_missing,
        ),
        onClick = { onEvent(BluetoothPickerEvent.AccessRequested) },
        showChevron = blocked,
    )
}

@Preview
@Composable
private fun BluetoothStatusRowsPreview() {
    DastLauncherTheme {
        BluetoothStatusRows(BluetoothSheetState(enabled = true, access = BluetoothAccess.Blocked), onEvent = {})
    }
}
