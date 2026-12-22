package dev.sebesta.dastlauncher.feature.glance.bluetooth

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothClass
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.core.content.IntentCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.core.model.bluetoothBatteryPercent
import javax.inject.Inject

@SuppressLint("MissingPermission")
internal class AndroidBluetoothPlatform @Inject constructor(
    @ApplicationContext private val context: Context,
) : BluetoothPlatform {
    private val manager: BluetoothManager? = context.getSystemService(BluetoothManager::class.java)
    private val adapter: BluetoothAdapter? get() = manager?.adapter

    override fun permissionGranted(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            context.checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED

    override fun adapterOn(): Boolean = adapter?.isEnabled == true

    override suspend fun connectedDevices(): List<BluetoothDeviceSnapshot> {
        val bluetooth = adapter ?: return emptyList()
        val bonded = bluetooth.bondedDevices.orEmpty().filter(HiddenBluetoothDeviceApi::isConnected)
        val lowEnergy = manager?.getConnectedDevices(BluetoothProfile.GATT).orEmpty()
        val audio = ConnectedProfileReader(context, bluetooth).connected()
        return (bonded + audio + lowEnergy).distinctBy { it.address }.mapNotNull { it.snapshot() }
    }

    override fun listen(onEvent: (BluetoothBroadcastEvent) -> Unit): AutoCloseable {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                eventOf(intent)?.let(onEvent)
            }
        }
        val filter = IntentFilter().apply { BluetoothBroadcasts.actions.forEach(::addAction) }
        ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_EXPORTED)
        return AutoCloseable { runCatching { context.unregisterReceiver(receiver) } }
    }

    private fun eventOf(intent: Intent): BluetoothBroadcastEvent? {
        val device = IntentCompat.getParcelableExtra(intent, BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
        val stateExtra = if (intent.action == BluetoothAdapter.ACTION_STATE_CHANGED) {
            BluetoothAdapter.EXTRA_STATE
        } else {
            BluetoothProfile.EXTRA_STATE
        }
        return BluetoothBroadcasts.eventFor(
            action = intent.action,
            device = device?.snapshot(),
            batteryLevel = intent.getIntExtra(BluetoothBroadcasts.EXTRA_BATTERY_LEVEL, UNKNOWN),
            state = intent.getIntExtra(stateExtra, UNKNOWN),
            stillConnected = device != null && HiddenBluetoothDeviceApi.isConnected(device),
        )
    }

    private fun BluetoothDevice.snapshot(): BluetoothDeviceSnapshot? = try {
        val kind: BluetoothClass? = bluetoothClass
        BluetoothDeviceSnapshot(
            address = address,
            name = name,
            deviceClass = kind?.deviceClass ?: 0,
            majorClass = kind?.majorDeviceClass ?: 0,
            batteryPercent = bluetoothBatteryPercent(HiddenBluetoothDeviceApi.batteryLevel(this)),
        )
    } catch (_: SecurityException) {
        null
    }

    private companion object {
        const val UNKNOWN = -1
    }
}
