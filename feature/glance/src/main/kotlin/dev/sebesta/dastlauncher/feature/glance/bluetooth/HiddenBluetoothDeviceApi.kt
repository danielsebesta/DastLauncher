package dev.sebesta.dastlauncher.feature.glance.bluetooth

import android.bluetooth.BluetoothDevice

internal object HiddenBluetoothDeviceApi {
    private const val UNKNOWN_LEVEL = -1

    private val isConnected = methodOrNull("isConnected")
    private val batteryLevel = methodOrNull("getBatteryLevel")

    fun isConnected(device: BluetoothDevice): Boolean =
        runCatching { isConnected?.invoke(device) as? Boolean }.getOrNull() == true

    fun batteryLevel(device: BluetoothDevice): Int =
        runCatching { batteryLevel?.invoke(device) as? Int }.getOrNull() ?: UNKNOWN_LEVEL

    private fun methodOrNull(name: String) = runCatching { BluetoothDevice::class.java.getMethod(name) }.getOrNull()
}
