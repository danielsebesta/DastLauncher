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
                summary = stringResource(R.string.glance_menu_bluetooth_summary),
                checked = state.enabled,
                onCheckedChange = { onEvent(BluetoothPickerEvent.EnabledChanged(it)) },
            )
        }
        if (state.enabled) {
            item { AccessRow(state.access, onEvent) }
            if (state.access == BluetoothAccess.Granted) {
                item {
                    SettingsValueRow(
                        title = stringResource(R.string.glance_bluetooth_radio),
                        value = stringResource(
                            if (state.adapterOn) R.string.glance_bluetooth_on else R.string.glance_bluetooth_off,
                        ),
                        onClick = { onEvent(BluetoothPickerEvent.SettingsRequested) },
                    )
                }
            }
        }
    }
}

@Composable
private fun AccessRow(access: BluetoothAccess, onEvent: (BluetoothPickerEvent) -> Unit) {
    val title = stringResource(R.string.glance_bluetooth_access)
    val state = stringResource(
        when (access) {
            BluetoothAccess.Granted -> R.string.glance_bluetooth_access_allowed
            BluetoothAccess.Missing -> R.string.glance_bluetooth_access_missing
            BluetoothAccess.Blocked -> R.string.glance_bluetooth_access_blocked
        },
    )
    SettingsNavigationRow(
        title = title,
        summary = state,
        onClick = { onEvent(BluetoothPickerEvent.AccessRequested) },
        enabled = access != BluetoothAccess.Granted,
        showChevron = access == BluetoothAccess.Blocked,
    )
}

@Preview
@Composable
private fun BluetoothStatusRowsPreview() {
    DastLauncherTheme {
        BluetoothStatusRows(BluetoothSheetState(enabled = true, access = BluetoothAccess.Blocked), onEvent = {})
    }
}
