package dev.sebesta.dastlauncher.feature.glance.bluetooth

import androidx.compose.runtime.Immutable

@Immutable
data class BluetoothSheetState(
    val enabled: Boolean = false,
    val access: BluetoothAccess = BluetoothAccess.Missing,
    val adapterOn: Boolean = false,
    val devices: List<BluetoothGlanceDevice> = emptyList(),
    val pinnedAddress: String? = null,
)
