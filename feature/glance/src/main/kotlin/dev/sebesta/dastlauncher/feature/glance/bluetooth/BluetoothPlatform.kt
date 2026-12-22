package dev.sebesta.dastlauncher.feature.glance.bluetooth

internal interface BluetoothPlatform {
    fun permissionGranted(): Boolean

    fun adapterOn(): Boolean

    suspend fun connectedDevices(): List<BluetoothDeviceSnapshot>

    fun listen(onEvent: (BluetoothBroadcastEvent) -> Unit): AutoCloseable
}
