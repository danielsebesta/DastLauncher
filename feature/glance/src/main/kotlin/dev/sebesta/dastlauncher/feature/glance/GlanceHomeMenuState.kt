package dev.sebesta.dastlauncher.feature.glance

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.feature.glance.bluetooth.BluetoothSheetState

@Immutable
data class GlanceHomeMenuState(
    val nextEvent: Boolean,
    val batteryPercentage: Boolean,
    val mediaControlsAvailable: Boolean,
    val mediaControlsHidden: Boolean,
    val clockStyle: GlanceClockStyle = GlanceClockStyle.Default,
    val dotMatrix: DotMatrixClockOptions = DotMatrixClockOptions(),
    val clock: String = "",
    val bluetooth: BluetoothSheetState = BluetoothSheetState(),
)
