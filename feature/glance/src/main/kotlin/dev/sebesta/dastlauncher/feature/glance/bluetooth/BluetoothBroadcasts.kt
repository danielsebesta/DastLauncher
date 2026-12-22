package dev.sebesta.dastlauncher.feature.glance.bluetooth

import android.bluetooth.BluetoothA2dp
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothHeadset
import android.bluetooth.BluetoothProfile

internal object BluetoothBroadcasts {
    const val ACTION_BATTERY_LEVEL_CHANGED = "android.bluetooth.device.action.BATTERY_LEVEL_CHANGED"
    const val EXTRA_BATTERY_LEVEL = "android.bluetooth.device.extra.BATTERY_LEVEL"

    val actions = listOf(
        BluetoothDevice.ACTION_ACL_CONNECTED,
        BluetoothDevice.ACTION_ACL_DISCONNECTED,
        ACTION_BATTERY_LEVEL_CHANGED,
        BluetoothAdapter.ACTION_STATE_CHANGED,
        BluetoothA2dp.ACTION_CONNECTION_STATE_CHANGED,
        BluetoothHeadset.ACTION_CONNECTION_STATE_CHANGED,
    )

    fun eventFor(
        action: String?,
        device: BluetoothDeviceSnapshot?,
        batteryLevel: Int,
        state: Int,
        stillConnected: Boolean = false,
    ): BluetoothBroadcastEvent? = when (action) {
        BluetoothDevice.ACTION_ACL_CONNECTED -> device?.let(BluetoothBroadcastEvent::Connected)

        BluetoothDevice.ACTION_ACL_DISCONNECTED ->
            device?.takeUnless { stillConnected }?.let { BluetoothBroadcastEvent.Disconnected(it.address) }

        ACTION_BATTERY_LEVEL_CHANGED -> device?.let { BluetoothBroadcastEvent.BatteryChanged(it, batteryLevel) }

        BluetoothAdapter.ACTION_STATE_CHANGED -> adapterEvent(state)

        BluetoothA2dp.ACTION_CONNECTION_STATE_CHANGED, BluetoothHeadset.ACTION_CONNECTION_STATE_CHANGED ->
            device?.takeIf { state == BluetoothProfile.STATE_CONNECTED }?.let(BluetoothBroadcastEvent::Connected)

        else -> null
    }

    private fun adapterEvent(state: Int): BluetoothBroadcastEvent? = when (state) {
        BluetoothAdapter.STATE_ON -> BluetoothBroadcastEvent.AdapterOn
        BluetoothAdapter.STATE_TURNING_OFF, BluetoothAdapter.STATE_OFF -> BluetoothBroadcastEvent.AdapterOff
        else -> null
    }
}
