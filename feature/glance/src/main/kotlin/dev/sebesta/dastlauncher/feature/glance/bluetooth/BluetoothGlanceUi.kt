package dev.sebesta.dastlauncher.feature.glance.bluetooth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material.icons.outlined.Computer
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Earbuds
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.Headset
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.Mouse
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.Speaker
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.Watch
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.DastBottomSheet
import dev.sebesta.dastlauncher.core.designsystem.component.SegmentedCardGroup
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.model.BluetoothDeviceIcon
import dev.sebesta.dastlauncher.feature.glance.R
import androidx.compose.material.icons.filled.Watch as FilledWatch

internal fun BluetoothDeviceIcon.imageVector(): ImageVector = when (this) {
    BluetoothDeviceIcon.Earbuds -> Icons.Outlined.Earbuds
    BluetoothDeviceIcon.Headphones -> Icons.Outlined.Headphones
    BluetoothDeviceIcon.Headset -> Icons.Outlined.Headset
    BluetoothDeviceIcon.Speaker -> Icons.Outlined.Speaker
    BluetoothDeviceIcon.Watch -> Icons.Outlined.Watch
    BluetoothDeviceIcon.Smartwatch -> Icons.Filled.FilledWatch
    BluetoothDeviceIcon.Phone -> Icons.Outlined.Smartphone
    BluetoothDeviceIcon.Computer -> Icons.Outlined.Computer
    BluetoothDeviceIcon.Keyboard -> Icons.Outlined.Keyboard
    BluetoothDeviceIcon.Mouse -> Icons.Outlined.Mouse
    BluetoothDeviceIcon.Gamepad -> Icons.Outlined.SportsEsports
    BluetoothDeviceIcon.Car -> Icons.Outlined.DirectionsCar
    BluetoothDeviceIcon.Generic -> Icons.Outlined.Bluetooth
}

@Composable
internal fun BluetoothDeviceIcon.label(): String = stringResource(
    when (this) {
        BluetoothDeviceIcon.Earbuds -> R.string.glance_bluetooth_icon_earbuds
        BluetoothDeviceIcon.Headphones -> R.string.glance_bluetooth_icon_headphones
        BluetoothDeviceIcon.Headset -> R.string.glance_bluetooth_icon_headset
        BluetoothDeviceIcon.Speaker -> R.string.glance_bluetooth_icon_speaker
        BluetoothDeviceIcon.Watch -> R.string.glance_bluetooth_icon_watch
        BluetoothDeviceIcon.Smartwatch -> R.string.glance_bluetooth_icon_smartwatch
        BluetoothDeviceIcon.Phone -> R.string.glance_bluetooth_icon_phone
        BluetoothDeviceIcon.Computer -> R.string.glance_bluetooth_icon_computer
        BluetoothDeviceIcon.Keyboard -> R.string.glance_bluetooth_icon_keyboard
        BluetoothDeviceIcon.Mouse -> R.string.glance_bluetooth_icon_mouse
        BluetoothDeviceIcon.Gamepad -> R.string.glance_bluetooth_icon_gamepad
        BluetoothDeviceIcon.Car -> R.string.glance_bluetooth_icon_car
        BluetoothDeviceIcon.Generic -> R.string.glance_bluetooth_icon_generic
    },
)

internal sealed interface BluetoothPickerEvent {
    data class Pinned(val address: String?) : BluetoothPickerEvent

    data class OverrideSaved(val address: String, val override: BluetoothDeviceOverride) : BluetoothPickerEvent

    data class EnabledChanged(val enabled: Boolean) : BluetoothPickerEvent

    data object AccessRequested : BluetoothPickerEvent

    data object SettingsRequested : BluetoothPickerEvent
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BluetoothDeviceSheet(
    state: BluetoothSheetState,
    onEvent: (BluetoothPickerEvent) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    DastBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        BluetoothDeviceSheetContent(
            state = state,
            onEvent = onEvent,
        )
    }
}

@Composable
internal fun BluetoothDeviceSheetContent(
    state: BluetoothSheetState,
    onEvent: (BluetoothPickerEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    var editingAddress by remember { mutableStateOf<String?>(null) }
    val editing = state.devices.firstOrNull { it.address == editingAddress }
    if (editing != null) {
        BluetoothOverrideEditor(
            device = editing,
            onSave = {
                onEvent(BluetoothPickerEvent.OverrideSaved(editing.address, it))
                editingAddress = null
            },
            onCancel = { editingAddress = null },
            modifier = modifier,
        )
        return
    }
    Column(
        modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = Spacing.Large, vertical = Spacing.Medium),
        verticalArrangement = Arrangement.spacedBy(Spacing.Large),
    ) {
        Text(
            text = stringResource(R.string.glance_bluetooth_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.semantics { heading() },
        )
        BluetoothStatusRows(state, onEvent)
        BluetoothDeviceChoices(state = state, onEdit = { editingAddress = it.address }, onEvent = onEvent)
    }
}

@Composable
private fun BluetoothDeviceChoices(
    state: BluetoothSheetState,
    onEdit: (BluetoothGlanceDevice) -> Unit,
    onEvent: (BluetoothPickerEvent) -> Unit,
) {
    when {
        !state.enabled || state.access != BluetoothAccess.Granted || !state.adapterOn -> Unit
        state.devices.isEmpty() -> BluetoothChoiceMessage(R.string.glance_bluetooth_none_connected)
        else -> BluetoothDeviceRows(state.devices, state.pinnedAddress, onEdit, onEvent)
    }
}

@Composable
private fun BluetoothChoiceMessage(message: Int) {
    Text(
        text = stringResource(message),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun BluetoothDeviceRows(
    devices: List<BluetoothGlanceDevice>,
    pinnedAddress: String?,
    onEdit: (BluetoothGlanceDevice) -> Unit,
    onEvent: (BluetoothPickerEvent) -> Unit,
) {
    SegmentedCardGroup {
        item {
            SettingsNavigationRow(
                title = stringResource(R.string.glance_bluetooth_automatic),
                summary = stringResource(R.string.glance_bluetooth_automatic_summary),
                onClick = { onEvent(BluetoothPickerEvent.Pinned(null)) },
                icon = rememberVectorPainter(Icons.Outlined.Bluetooth),
                showChevron = false,
                highlighted = pinnedAddress == null,
            )
        }
        devices.forEach { device ->
            item {
                val name = device.displayName ?: stringResource(R.string.glance_bluetooth_device)
                SettingsNavigationRow(
                    title = name,
                    summary = device.batteryPercent?.let {
                        stringResource(R.string.glance_bluetooth_battery_percent, it)
                    } ?: stringResource(R.string.glance_bluetooth_battery_unknown),
                    onClick = { onEvent(BluetoothPickerEvent.Pinned(device.address)) },
                    icon = rememberVectorPainter(device.icon.imageVector()),
                    trailingContent = { EditDeviceButton(name, onClick = { onEdit(device) }) },
                    highlighted = device.pinned,
                )
            }
        }
    }
}

@Composable
private fun EditDeviceButton(name: String, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(
            imageVector = Icons.Outlined.Edit,
            contentDescription = stringResource(R.string.glance_bluetooth_edit_device, name),
        )
    }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun BluetoothDeviceSheetContentPreview() {
    DastLauncherTheme {
        BluetoothDeviceSheetContent(
            state = BluetoothSheetState(
                enabled = true,
                access = BluetoothAccess.Granted,
                adapterOn = true,
                devices = listOf(
                    BluetoothGlanceDevice(
                        address = "00:11:22:33:44:55",
                        displayName = "Headphones",
                        icon = BluetoothDeviceIcon.Headphones,
                        batteryPercent = 80,
                        alias = null,
                        manualIcon = null,
                        pinned = true,
                    ),
                    BluetoothGlanceDevice(
                        address = "66:77:88:99:AA:BB",
                        displayName = "Watch",
                        icon = BluetoothDeviceIcon.Smartwatch,
                        batteryPercent = null,
                        alias = null,
                        manualIcon = null,
                        pinned = false,
                    ),
                ),
                pinnedAddress = "00:11:22:33:44:55",
            ),
            onEvent = {},
        )
    }
}
