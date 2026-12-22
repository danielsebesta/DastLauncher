package dev.sebesta.dastlauncher.feature.glance.bluetooth

import kotlinx.coroutines.flow.StateFlow

interface BluetoothGlanceSource {
    val devices: StateFlow<Map<String, BluetoothDeviceSnapshot>>

    val adapterOn: StateFlow<Boolean>

    fun permissionGranted(): Boolean

    fun start(owner: Any)

    fun stop(owner: Any)
}
