package dev.sebesta.dastlauncher.feature.glance

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.feature.glance.bluetooth.BluetoothGlanceDevice

/** Everything the glance / home menu sheet needs to draw its rows. */
@Immutable
data class GlanceHomeMenuState(
    val nextEvent: Boolean,
    /** True while battery mode is Always (Niagara "Show battery percentage"). */
    val batteryPercentage: Boolean,
    val mediaControlsAvailable: Boolean,
    val mediaControlsHidden: Boolean,
    val clockStyle: GlanceClockStyle = GlanceClockStyle.Default,
    /** How the dot-matrix style draws its dots, for its controls in the clock-style sheet. */
    val dotMatrix: DotMatrixClockOptions = DotMatrixClockOptions(),
    /** The device's clock text now, which each style in the clock-style picker draws as its live preview. */
    val clock: String = "",
    val bluetoothEnabled: Boolean = false,
    val bluetoothDevices: List<BluetoothGlanceDevice> = emptyList(),
    val bluetoothPinnedAddress: String? = null,
    val bluetoothPermissionGranted: Boolean = false,
)
