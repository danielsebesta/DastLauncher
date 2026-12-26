package dev.sebesta.dastlauncher.feature.glance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.OpenWith
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material.icons.outlined.WbCloudy
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.DastBottomSheet
import dev.sebesta.dastlauncher.core.designsystem.component.RetainedSheet
import dev.sebesta.dastlauncher.core.designsystem.component.SegmentedCardGroup
import dev.sebesta.dastlauncher.core.designsystem.component.SegmentedCardGroupScope
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsSwitchRow
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsValueRow
import dev.sebesta.dastlauncher.core.designsystem.component.SheetTitle
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.glance.bluetooth.BluetoothDeviceSheet
import dev.sebesta.dastlauncher.feature.glance.bluetooth.toGlanceEvent
import dev.sebesta.dastlauncher.feature.glance.clockstyle.ClockStyleSheet
import dev.sebesta.dastlauncher.feature.glance.clockstyle.labelRes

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
    DastBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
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
        SheetTitle(
            text = stringResource(R.string.glance_menu_title),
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
    RetainedSheet(visible = choosingBluetoothDevice) {
        BluetoothDeviceSheet(
            state = state.bluetooth,
            onEvent = { onEvent(it.toGlanceEvent()) },
            onDismiss = { choosingBluetoothDevice = false },
        )
    }
    RetainedSheet(visible = choosingClockStyle) {
        ClockStyleSheet(
            selected = state.clockStyle,
            clock = state.clock,
            onSelect = {
                onEvent(GlanceEvent.ClockStyleChanged(it))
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
            checked = state.bluetooth.enabled,
            onCheckedChange = { onEvent(GlanceEvent.BluetoothEnabledChanged(it)) },
            icon = menuIcon(Icons.Outlined.Bluetooth),
        )
    }
    if (state.bluetooth.enabled) {
        item {
            SettingsNavigationRow(
                title = stringResource(R.string.glance_menu_bluetooth_choose),
                onClick = onChooseBluetoothDevice,
                icon = menuIcon(Icons.Outlined.Bluetooth),
            )
        }
    }
    if (state.steps.available) {
        item {
            SettingsSwitchRow(
                title = stringResource(R.string.glance_menu_steps),
                summary = stringResource(R.string.glance_menu_steps_summary),
                checked = state.steps.on,
                onCheckedChange = { onEvent(GlanceEvent.StepsEnabledChanged(it)) },
                icon = painterResource(R.drawable.glance_ic_steps),
            )
        }
    }
    item {
        SettingsSwitchRow(
            title = stringResource(R.string.glance_menu_weather),
            summary = stringResource(R.string.glance_menu_weather_summary),
            checked = state.weatherEnabled,
            onCheckedChange = { onEvent(GlanceEvent.WeatherEnabledChanged(it)) },
            icon = menuIcon(Icons.Outlined.WbCloudy),
        )
    }
    item {
        SettingsSwitchRow(
            title = stringResource(R.string.glance_menu_battery_percentage),
            summary = stringResource(R.string.glance_menu_battery_percentage_summary),
            checked = state.batteryPercentage,
            onCheckedChange = { onEvent(GlanceEvent.BatteryPercentageChanged(it)) },
            icon = painterResource(R.drawable.glance_ic_battery_3),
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
        item {
            SettingsNavigationRow(
                title = stringResource(R.string.glance_menu_notification_summary),
                summary = stringResource(R.string.glance_menu_notification_summary_summary),
                onClick = {
                    onDismiss()
                    onOpenNotificationSummary()
                },
                icon = menuIcon(Icons.Outlined.Notifications),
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
            )
        }
        item {
            SettingsNavigationRow(
                title = stringResource(R.string.glance_menu_go_to_favourites),
                onClick = {
                    onDismiss()
                    host.onGoToFavourites()
                },
                icon = menuIcon(Icons.Outlined.FavoriteBorder),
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
