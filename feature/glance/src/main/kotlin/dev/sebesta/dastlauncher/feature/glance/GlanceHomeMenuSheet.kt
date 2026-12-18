package dev.sebesta.dastlauncher.feature.glance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BatteryStd
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.OpenWith
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import dev.sebesta.dastlauncher.core.designsystem.component.SegmentedCardGroup
import dev.sebesta.dastlauncher.core.designsystem.component.SegmentedCardGroupScope
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsSwitchRow
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsValueRow
import dev.sebesta.dastlauncher.core.designsystem.systembars.sheetPropertiesOverScreen
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.glance.bluetooth.BluetoothDeviceSheet
import dev.sebesta.dastlauncher.feature.glance.bluetooth.BluetoothPickerEvent
import dev.sebesta.dastlauncher.feature.glance.clockstyle.ClockStyleSheet
import dev.sebesta.dastlauncher.feature.glance.clockstyle.labelRes

/**
 * Long-press on the glance header opens this sheet: glance & widget rows, then quick actions (behaviour reference
 * only from Niagara header sheet; strings and layout are our own).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun GlanceHomeMenuSheet(
    state: GlanceHomeMenuState,
    onEvent: (GlanceEvent) -> Unit,
    host: GlanceHomeMenuHost,
    onDismiss: () -> Unit,
    onOpenNotificationSummary: () -> Unit = {},
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    // BottomSheetDefaults.ExpandedShape is the M3 28dp top-corner sheet (matches the brief); designsystem stays
    // read-only in Wave 2. Prefer a named CornerRadius.MenuSheet token later if sheets diverge.
    ModalBottomSheet(
        properties = sheetPropertiesOverScreen(),
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = BottomSheetDefaults.ExpandedShape,
    ) {
        GlanceHomeMenuContent(
            state = state,
            onEvent = onEvent,
            host = host,
            onDismiss = onDismiss,
            onOpenNotificationSummary = onOpenNotificationSummary,
        )
    }
}

/** Sheet body without the modal wrapper, for previews and goldens. */
@Composable
internal fun GlanceHomeMenuContent(
    state: GlanceHomeMenuState,
    onEvent: (GlanceEvent) -> Unit,
    host: GlanceHomeMenuHost,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenNotificationSummary: () -> Unit = {},
) {
    var choosingClockStyle by remember { mutableStateOf(false) }
    var choosingBluetoothDevice by remember { mutableStateOf(false) }
    Column(
        modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = Spacing.Large, vertical = Spacing.Medium),
        verticalArrangement = Arrangement.spacedBy(Spacing.Large),
    ) {
        Text(
            text = stringResource(R.string.glance_menu_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.semantics { heading() },
        )
        GlanceAndWidgetsGroup(
            state = state,
            onEvent = onEvent,
            host = host,
            onDismiss = onDismiss,
            onChooseClockStyle = { choosingClockStyle = true },
            onChooseBluetoothDevice = { choosingBluetoothDevice = true },
        )
        QuickActionsGroup(
            host = host,
            onDismiss = onDismiss,
            onOpenNotificationSummary = onOpenNotificationSummary,
        )
    }
    if (choosingBluetoothDevice) {
        BluetoothDeviceSheet(
            devices = state.bluetoothDevices,
            pinnedAddress = state.bluetoothPinnedAddress,
            permissionGranted = state.bluetoothPermissionGranted,
            onEvent = { event ->
                when (event) {
                    is BluetoothPickerEvent.Pinned -> onEvent(GlanceEvent.BluetoothDevicePinned(event.address))

                    is BluetoothPickerEvent.OverrideSaved ->
                        onEvent(GlanceEvent.BluetoothOverrideSaved(event.address, event.override))
                }
            },
            onDismiss = { choosingBluetoothDevice = false },
        )
    }
    if (choosingClockStyle) {
        ClockStyleSheet(
            selected = state.clockStyle,
            clock = state.clock,
            onSelect = {
                onEvent(GlanceEvent.ClockStyleChanged(it))
                // The dot matrix keeps the sheet open: its controls appear under the grid once it is selected.
                if (it != GlanceClockStyle.DotMatrix) choosingClockStyle = false
            },
            onDismiss = { choosingClockStyle = false },
            dotMatrix = state.dotMatrix,
            onDotMatrixChange = { onEvent(GlanceEvent.DotMatrixOptionsChanged(it)) },
        )
    }
}

@Composable
private fun GlanceAndWidgetsGroup(
    state: GlanceHomeMenuState,
    onEvent: (GlanceEvent) -> Unit,
    host: GlanceHomeMenuHost,
    onDismiss: () -> Unit,
    onChooseClockStyle: () -> Unit,
    onChooseBluetoothDevice: () -> Unit,
) {
    SegmentedCardGroup {
        item {
            SettingsValueRow(
                title = stringResource(R.string.glance_menu_clock_style),
                value = stringResource(state.clockStyle.labelRes()),
                onClick = onChooseClockStyle,
                icon = menuIcon(Icons.Outlined.Schedule),
            )
        }
        item {
            SettingsSwitchRow(
                title = stringResource(R.string.glance_menu_calendar),
                summary = stringResource(R.string.glance_menu_calendar_summary),
                checked = state.nextEvent,
                onCheckedChange = { onEvent(GlanceEvent.NextEventChanged(it)) },
                icon = menuIcon(Icons.Outlined.CalendarMonth),
            )
        }
        widgetRows(host = host, onDismiss = onDismiss)
        mediaAndBatteryRows(state = state, onEvent = onEvent, onChooseBluetoothDevice = onChooseBluetoothDevice)
    }
}

private fun SegmentedCardGroupScope.widgetRows(host: GlanceHomeMenuHost, onDismiss: () -> Unit) {
    item {
        SettingsNavigationRow(
            title = stringResource(R.string.glance_menu_add_widget),
            onClick = {
                onDismiss()
                host.onAddWidget()
            },
            icon = menuIcon(Icons.Outlined.Widgets),
            showChevron = false,
        )
    }
    if (host.widgetPlaced) {
        item {
            SettingsNavigationRow(
                title = stringResource(R.string.glance_menu_move_resize_widget),
                onClick = {
                    onDismiss()
                    host.onMoveResizeWidget()
                },
                icon = menuIcon(Icons.Outlined.OpenWith),
                showChevron = false,
            )
        }
    }
}

private fun SegmentedCardGroupScope.mediaAndBatteryRows(
    state: GlanceHomeMenuState,
    onEvent: (GlanceEvent) -> Unit,
    onChooseBluetoothDevice: () -> Unit,
) {
    if (state.mediaControlsAvailable) {
        item {
            SettingsSwitchRow(
                title = stringResource(R.string.glance_menu_show_media),
                checked = !state.mediaControlsHidden,
                onCheckedChange = { onEvent(GlanceEvent.MediaVisibilityToggled) },
                icon = menuIcon(Icons.Outlined.MusicNote),
            )
        }
    }
    item {
        SettingsSwitchRow(
            title = stringResource(R.string.glance_menu_bluetooth),
            summary = stringResource(R.string.glance_menu_bluetooth_summary),
            checked = state.bluetoothEnabled,
            onCheckedChange = { onEvent(GlanceEvent.BluetoothEnabledChanged(it)) },
            icon = menuIcon(Icons.Outlined.Bluetooth),
        )
    }
    if (state.bluetoothEnabled) {
        item {
            SettingsNavigationRow(
                title = stringResource(R.string.glance_menu_bluetooth_choose),
                onClick = onChooseBluetoothDevice,
                icon = menuIcon(Icons.Outlined.Bluetooth),
                showChevron = false,
            )
        }
    }
    item {
        SettingsSwitchRow(
            title = stringResource(R.string.glance_menu_battery_percentage),
            summary = stringResource(R.string.glance_menu_battery_percentage_summary),
            checked = state.batteryPercentage,
            onCheckedChange = { onEvent(GlanceEvent.BatteryPercentageChanged(it)) },
            icon = menuIcon(Icons.Outlined.BatteryStd),
        )
    }
}

@Composable
private fun QuickActionsGroup(
    host: GlanceHomeMenuHost,
    onDismiss: () -> Unit,
    onOpenNotificationSummary: () -> Unit,
) {
    SegmentedCardGroup {
        // The summary is reached by a tap here, and the menu itself by the header's labelled long-press action,
        // so it never depends on a gesture (notifications spec §2.9 rule 37).
        item {
            SettingsNavigationRow(
                title = stringResource(R.string.glance_menu_notification_summary),
                summary = stringResource(R.string.glance_menu_notification_summary_summary),
                onClick = {
                    onDismiss()
                    onOpenNotificationSummary()
                },
                icon = menuIcon(Icons.Outlined.Notifications),
                showChevron = false,
            )
        }
        item {
            SettingsNavigationRow(
                title = stringResource(R.string.glance_menu_move_block),
                onClick = {
                    onDismiss()
                    host.onMoveClockAndFavourites()
                },
                icon = menuIcon(Icons.Outlined.SwapVert),
                showChevron = false,
            )
        }
        item {
            SettingsNavigationRow(
                title = stringResource(R.string.glance_menu_go_to_favourites),
                summary = stringResource(R.string.glance_menu_go_to_favourites_summary),
                onClick = {
                    onDismiss()
                    host.onGoToFavourites()
                },
                icon = menuIcon(Icons.Outlined.FavoriteBorder),
                showChevron = false,
            )
        }
        item {
            SettingsNavigationRow(
                title = stringResource(R.string.glance_menu_settings),
                onClick = {
                    onDismiss()
                    host.onOpenSettings()
                },
                icon = menuIcon(Icons.Outlined.Settings),
                showChevron = false,
            )
        }
    }
}

@Composable
private fun menuIcon(image: ImageVector) = rememberVectorPainter(image)

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun GlanceHomeMenuContentPreview() {
    DastLauncherTheme {
        GlanceHomeMenuContent(
            state = GlanceHomeMenuState(
                nextEvent = false,
                batteryPercentage = false,
                mediaControlsAvailable = true,
                mediaControlsHidden = false,
            ),
            onEvent = {},
            host = GlanceHomeMenuHost(widgetPlaced = true),
            onDismiss = {},
        )
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun GlanceHomeMenuContentNoWidgetPreview() {
    DastLauncherTheme {
        GlanceHomeMenuContent(
            state = GlanceHomeMenuState(
                nextEvent = true,
                batteryPercentage = true,
                mediaControlsAvailable = false,
                mediaControlsHidden = false,
            ),
            onEvent = {},
            host = GlanceHomeMenuHost(widgetPlaced = false),
            onDismiss = {},
        )
    }
}
