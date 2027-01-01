package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.RetainedSheet
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsSwitchRow
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsValueRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.glance.GlanceClockStyle
import dev.sebesta.dastlauncher.feature.glance.GlanceTapAction
import dev.sebesta.dastlauncher.feature.glance.bluetooth.BluetoothAccess
import dev.sebesta.dastlauncher.feature.glance.bluetooth.BluetoothSheetState
import dev.sebesta.dastlauncher.feature.glance.clockstyle.labelRes
import dev.sebesta.dastlauncher.feature.glance.weather.WeatherSettingsState
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.SettingsEvent
import dev.sebesta.dastlauncher.feature.settings.SettingsUiState
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewData
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting
import dev.sebesta.dastlauncher.feature.glance.R as GlanceR

@Composable
internal fun GlanceSettingsPage(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    clockStyle: GlanceClockStyle,
    clockTapAction: GlanceTapAction,
    dateTapAction: GlanceTapAction,
    modifier: Modifier = Modifier,
    bluetooth: BluetoothSheetState = BluetoothSheetState(),
    weather: WeatherSettingsState = WeatherSettingsState(),
) {
    var choosingTap by rememberSaveable { mutableStateOf<TapTarget?>(null) }
    var pickingAppFor by rememberSaveable { mutableStateOf<TapTarget?>(null) }
    var explainingLock by rememberSaveable { mutableStateOf(false) }
    val enabled = !state.isLoading
    SettingsPageColumn(modifier = modifier) {
        SettingsCardGroup {
            setting(SearchableSetting.GlanceClockStyle) {
                SettingsValueRow(
                    title = stringResource(R.string.settings_clock_style_title),
                    value = stringResource(clockStyle.labelRes()),
                    onClick = { onEvent(SettingsEvent.ClockStyleRequested) },
                    enabled = enabled,
                )
            }
            setting(SearchableSetting.ClockTap) {
                SettingsValueRow(
                    title = stringResource(R.string.settings_clock_tap_title),
                    value = clockTapAction.label(state.gestureAppOptions),
                    onClick = { choosingTap = TapTarget.Clock },
                    enabled = enabled,
                )
            }
            setting(SearchableSetting.DateTap) {
                SettingsValueRow(
                    title = stringResource(R.string.settings_date_tap_title),
                    value = dateTapAction.label(state.gestureAppOptions),
                    onClick = { choosingTap = TapTarget.Date },
                    enabled = enabled,
                )
            }
            headerExtras(state, bluetooth, onEvent)
        }
        WeatherSettingsGroup(state, weather, onEvent)
    }
    TapActionDialogs(
        state = state,
        choosing = choosingTap,
        pickingAppFor = pickingAppFor,
        onChoosing = { choosingTap = it },
        onPickingAppFor = { pickingAppFor = it },
        clockTapAction = clockTapAction,
        dateTapAction = dateTapAction,
        onEvent = { event ->
            onEvent(event)
            explainingLock = event.bindsLockWithoutService(state.lockServiceEnabled)
        },
    )
    RetainedSheet(visible = explainingLock) {
        LockDisclosureSheet(
            onContinue = {
                explainingLock = false
                onEvent(SettingsEvent.OpenAccessibilitySettingsRequested)
            },
            onDismiss = { explainingLock = false },
        )
    }
}

private fun SettingsEvent.bindsLockWithoutService(lockServiceEnabled: Boolean): Boolean {
    val action = when (this) {
        is SettingsEvent.ClockTapActionSelected -> action
        is SettingsEvent.DateTapActionSelected -> action
        else -> null
    }
    return action == GlanceTapAction.LockScreen && !lockServiceEnabled
}

private fun SettingsCardGroupScope.headerExtras(
    state: SettingsUiState,
    bluetooth: BluetoothSheetState,
    onEvent: (SettingsEvent) -> Unit,
) {
    setting(SearchableSetting.NextEvent) {
        SettingsSwitchRow(
            title = stringResource(GlanceR.string.glance_menu_calendar),
            summary = stringResource(GlanceR.string.glance_menu_calendar_summary),
            checked = state.nextEvent,
            onCheckedChange = { onEvent(SettingsEvent.NextEventChanged(it)) },
            enabled = !state.isLoading,
        )
    }
    if (state.steps.available) {
        setting(SearchableSetting.Steps) {
            SettingsSwitchRow(
                title = stringResource(GlanceR.string.glance_menu_steps),
                checked = state.steps.on,
                onCheckedChange = { onEvent(SettingsEvent.StepsChanged(it)) },
                enabled = !state.isLoading,
            )
        }
    }
    setting(SearchableSetting.BluetoothDevice) {
        SettingsNavigationRow(
            title = stringResource(GlanceR.string.glance_menu_bluetooth),
            summary = bluetooth.summary(),
            onClick = { onEvent(SettingsEvent.BluetoothDeviceRequested) },
            enabled = !state.isLoading,
        )
    }
    setting(SearchableSetting.BatteryPercentage) {
        SettingsSwitchRow(
            title = stringResource(GlanceR.string.glance_menu_battery_percentage),
            checked = state.batteryPercentage,
            onCheckedChange = { onEvent(SettingsEvent.BatteryPercentageChanged(it)) },
            enabled = !state.isLoading,
        )
    }
}

@Composable
private fun BluetoothSheetState.summary(): String {
    val pinned = devices.firstOrNull { it.address == pinnedAddress }
    return when {
        !enabled -> stringResource(GlanceR.string.glance_bluetooth_off)
        access == BluetoothAccess.Missing -> stringResource(GlanceR.string.glance_bluetooth_access_missing)
        access == BluetoothAccess.Blocked -> stringResource(GlanceR.string.glance_bluetooth_access_blocked)
        pinnedAddress == null -> stringResource(GlanceR.string.glance_bluetooth_automatic)
        else -> pinned?.displayName ?: stringResource(GlanceR.string.glance_bluetooth_device)
    }
}

private enum class TapTarget { Clock, Date }

@Composable
private fun TapActionDialogs(
    state: SettingsUiState,
    choosing: TapTarget?,
    pickingAppFor: TapTarget?,
    onChoosing: (TapTarget?) -> Unit,
    onPickingAppFor: (TapTarget?) -> Unit,
    clockTapAction: GlanceTapAction,
    dateTapAction: GlanceTapAction,
    onEvent: (SettingsEvent) -> Unit,
) {
    choosing?.let { target ->
        TapActionPickerDialog(
            title = stringResource(
                if (target == TapTarget.Clock) R.string.settings_clock_tap_title else R.string.settings_date_tap_title,
            ),
            selected = if (target == TapTarget.Clock) clockTapAction else dateTapAction,
            lockServiceEnabled = state.lockServiceEnabled,
            onSelect = { choice ->
                onChoosing(null)
                when (choice) {
                    TapActionChoice.OpenApp -> onPickingAppFor(target)
                    is TapActionChoice.Fixed -> onEvent(target.actionEvent(choice.action))
                }
            },
            onDismiss = { onChoosing(null) },
        )
    }
    pickingAppFor?.let { target ->
        AppPickerDialog(
            options = state.gestureAppOptions.distinctBy { it.packageName to it.activityName },
            onSelect = { option ->
                onPickingAppFor(null)
                onEvent(
                    target.actionEvent(
                        GlanceTapAction.OpenApp(option.packageName, option.activityName),
                    ),
                )
            },
            onDismiss = { onPickingAppFor(null) },
        )
    }
}

private fun TapTarget.actionEvent(action: GlanceTapAction): SettingsEvent = when (this) {
    TapTarget.Clock -> SettingsEvent.ClockTapActionSelected(action)
    TapTarget.Date -> SettingsEvent.DateTapActionSelected(action)
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun GlanceSettingsPagePreview() {
    DastLauncherTheme {
        GlanceSettingsPage(
            state = SettingsPreviewData.glance,
            onEvent = {},
            clockStyle = GlanceClockStyle.Default,
            clockTapAction = GlanceTapAction.ClockDefault,
            dateTapAction = GlanceTapAction.DateDefault,
        )
    }
}
