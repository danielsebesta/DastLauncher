package dev.sebesta.dastlauncher.feature.glance

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.feature.glance.bluetooth.BluetoothGlanceDevice

@Immutable
data class GlanceHomeMenuState(
    val nextEvent: Boolean,
    val batteryPercentage: Boolean,
    val mediaControlsAvailable: Boolean,
    val mediaControlsHidden: Boolean,
    val clockStyle: GlanceClockStyle = GlanceClockStyle.Default,
    val dotMatrix: DotMatrixClockOptions = DotMatrixClockOptions(),
    val clock: String = "",
    val bluetoothEnabled: Boolean = false,
    val bluetoothDevices: List<BluetoothGlanceDevice> = emptyList(),
    val bluetoothPinnedAddress: String? = null,
    val bluetoothPermissionGranted: Boolean = false,
)
