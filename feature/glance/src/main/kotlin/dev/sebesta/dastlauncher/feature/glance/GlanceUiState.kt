package dev.sebesta.dastlauncher.feature.glance

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.model.WeatherSnapshot
import dev.sebesta.dastlauncher.feature.glance.bluetooth.BluetoothAccess
import dev.sebesta.dastlauncher.feature.glance.bluetooth.BluetoothGlanceDevice
import dev.sebesta.dastlauncher.feature.glance.bluetooth.BluetoothSheetState
import dev.sebesta.dastlauncher.feature.glance.steps.StepsState
import dev.sebesta.dastlauncher.feature.glance.weather.WeatherSettingsState
import dev.sebesta.dastlauncher.feature.glance.weather.WeatherUnit

@Immutable
data class GlanceUiState(
    val clock: String,
    val date: String,
    val slot: GlanceSlot? = null,
    val event: GlanceSlot.CalendarEvent? = null,
    val doNotDisturbOn: Boolean = false,
    val calendarPermissionToAsk: Boolean = false,
    val mediaControlsAvailable: Boolean = false,
    val mediaControlsHidden: Boolean = false,
    val menuOpen: Boolean = false,
    val nextEvent: Boolean = false,
    val batteryPercentage: Boolean = false,
    val batteryPercentOnDateLine: Int? = null,
    val clockStyle: GlanceClockStyle = GlanceClockStyle.Default,
    val dotMatrix: DotMatrixClockOptions = DotMatrixClockOptions(),
    val dateDots: String = "",
    val clockTapAction: GlanceTapAction = GlanceTapAction.ClockDefault,
    val dateTapAction: GlanceTapAction = GlanceTapAction.DateDefault,
    val bluetoothDevice: BluetoothGlanceDevice? = null,
    val bluetooth: BluetoothSheetState = BluetoothSheetState(),
    val bluetoothPermissionToAsk: Boolean = false,
    val bluetoothSheetOpen: Boolean = false,
    val steps: StepsState = StepsState(),
    val stepsPermissionToAsk: Boolean = false,
    val weather: WeatherSnapshot? = null,
    val weatherUnit: WeatherUnit = WeatherUnit.Auto,
    val weatherSettings: WeatherSettingsState = WeatherSettingsState(),
) {
    internal val batteryBesideDate: GlanceSlot.Battery?
        get() = if (clockStyle.stacked) slot as? GlanceSlot.Battery else null

    internal val dateInDots: Boolean
        get() = clockStyle == GlanceClockStyle.DotMatrix && dotMatrix.showDate && dateDots.isNotEmpty()

    val bluetoothAccessNeeded: Boolean
        get() = bluetooth.enabled && bluetooth.access != BluetoothAccess.Granted

    val menu: GlanceHomeMenuState
        get() = GlanceHomeMenuState(
            nextEvent = nextEvent,
            batteryPercentage = batteryPercentage,
            clockStyle = clockStyle,
            dotMatrix = dotMatrix,
            clock = clock,
            mediaControlsAvailable = mediaControlsAvailable,
            mediaControlsHidden = mediaControlsHidden,
            bluetooth = bluetooth,
            steps = steps,
            weatherEnabled = weatherSettings.enabled,
        )
}
