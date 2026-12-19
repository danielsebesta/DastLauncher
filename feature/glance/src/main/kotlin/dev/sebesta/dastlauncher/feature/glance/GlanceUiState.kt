package dev.sebesta.dastlauncher.feature.glance

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.feature.glance.bluetooth.BluetoothGlanceDevice

@Immutable
data class GlanceUiState(
    val clock: String,
    val date: String,
    val slot: GlanceSlot? = null,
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
    val bluetoothDevices: List<BluetoothGlanceDevice> = emptyList(),
    val bluetoothEnabled: Boolean = false,
    val bluetoothPinnedAddress: String? = null,
    val bluetoothPermissionGranted: Boolean = false,
    val bluetoothPermissionToAsk: Boolean = false,
    val bluetoothSheetOpen: Boolean = false,
) {
    val menu: GlanceHomeMenuState
        get() = GlanceHomeMenuState(
            nextEvent = nextEvent,
            batteryPercentage = batteryPercentage,
            clockStyle = clockStyle,
            dotMatrix = dotMatrix,
            clock = clock,
            mediaControlsAvailable = mediaControlsAvailable,
            mediaControlsHidden = mediaControlsHidden,
            bluetoothEnabled = bluetoothEnabled,
            bluetoothDevices = bluetoothDevices,
            bluetoothPinnedAddress = bluetoothPinnedAddress,
            bluetoothPermissionGranted = bluetoothPermissionGranted,
        )
}
