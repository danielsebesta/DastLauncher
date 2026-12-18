package dev.sebesta.dastlauncher.feature.glance.bluetooth

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The connected Bluetooth devices, from broadcasts only: no polling, no network, and nothing is read
 * until the user turns the glance row on and grants `BLUETOOTH_CONNECT` (API 31+; below that the normal
 * `BLUETOOTH` permission in the manifest is enough and there is no prompt).
 */
interface BluetoothGlanceSource {
    /** The connected set by address; empty while off, ungranted or unsupported. */
    val devices: StateFlow<Map<String, BluetoothDeviceSnapshot>>

    /** True when the platform lets us read device names and classes right now. */
    fun permissionGranted(): Boolean

    /** Arms the receiver and seeds the already-connected devices; safe to call again after a grant. */
    fun start()

    /** Disarms the receiver and forgets the connected set, when the user turns the row off. */
    fun stop()
}

/**
 * Broadcast mapping kept apart from the receiver so it can be tested without the platform: the battery
 * broadcast and its level extra are hidden platform constants (not in the public SDK), spelled out here.
 * A level of -1 means unknown and hides the percent; it is never shown as 0 %.
 */
internal object BluetoothBroadcasts {
    const val ACTION_BATTERY_LEVEL_CHANGED = "android.bluetooth.device.action.BATTERY_LEVEL_CHANGED"
    const val EXTRA_BATTERY_LEVEL = "android.bluetooth.device.extra.BATTERY_LEVEL"

    fun eventFor(
        action: String?,
        device: BluetoothDeviceSnapshot?,
        batteryLevel: Int,
        adapterState: Int,
    ): BluetoothBroadcastEvent? = when (action) {
        BluetoothDevice.ACTION_ACL_CONNECTED -> device?.let(BluetoothBroadcastEvent::Connected)

        BluetoothDevice.ACTION_ACL_DISCONNECTED -> device?.let { BluetoothBroadcastEvent.Disconnected(it.address) }

        ACTION_BATTERY_LEVEL_CHANGED -> device?.let { BluetoothBroadcastEvent.BatteryChanged(it, batteryLevel) }

        BluetoothAdapter.ACTION_STATE_CHANGED ->
            if (adapterState == BluetoothAdapter.STATE_OFF) BluetoothBroadcastEvent.AdapterOff else null

        else -> null
    }
}

@Singleton
internal class AndroidBluetoothGlanceSource @Inject constructor(
    @ApplicationContext private val context: Context,
) : BluetoothGlanceSource {
    private val mutableDevices = MutableStateFlow<Map<String, BluetoothDeviceSnapshot>>(emptyMap())

    override val devices: StateFlow<Map<String, BluetoothDeviceSnapshot>> = mutableDevices.asStateFlow()

    private var receiver: BroadcastReceiver? = null

    override fun permissionGranted(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            context.checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED

    override fun start() {
        if (!permissionGranted()) {
            mutableDevices.value = emptyMap()
            return
        }
        if (receiver == null) {
            val created = object : BroadcastReceiver() {
                override fun onReceive(context: Context, intent: Intent) {
                    val event = BluetoothBroadcasts.eventFor(
                        action = intent.action,
                        device = intent.bluetoothDevice()?.snapshot(),
                        batteryLevel = intent.getIntExtra(BluetoothBroadcasts.EXTRA_BATTERY_LEVEL, UNKNOWN_LEVEL),
                        adapterState = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.STATE_ON),
                    ) ?: return
                    mutableDevices.value = reduceBluetoothDevices(mutableDevices.value, event)
                }
            }
            register(created)
            receiver = created
        }
        seedConnected()
    }

    override fun stop() {
        receiver?.let { runCatching { context.unregisterReceiver(it) } }
        receiver = null
        mutableDevices.value = emptyMap()
    }

    /**
     * Devices connected before the receiver was armed never broadcast to us, so the start reads the
     * profile connection lists once. This is a one-shot read on start/resume, not polling; after it,
     * only broadcasts change the set. Battery stays unknown until a battery broadcast arrives, because
     * the public API has no per-device level to read.
     */
    private fun seedConnected() {
        val manager = context.getSystemService(BluetoothManager::class.java) ?: return
        if (manager.adapter?.isEnabled != true) {
            mutableDevices.value = emptyMap()
            return
        }
        val seeded = mutableDevices.value.toMutableMap()
        for (profile in seedProfiles()) {
            val connected = try {
                manager.getConnectedDevices(profile)
            } catch (_: IllegalArgumentException) {
                emptyList()
            } catch (_: SecurityException) {
                emptyList()
            }
            for (device in connected) {
                val snapshot = device.snapshot() ?: continue
                seeded[snapshot.address] = snapshot.copy(
                    batteryPercent = seeded[snapshot.address]?.batteryPercent,
                )
            }
        }
        mutableDevices.value = seeded
    }

    private fun register(receiver: BroadcastReceiver) {
        val filter = IntentFilter().apply {
            addAction(BluetoothDevice.ACTION_ACL_CONNECTED)
            addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED)
            addAction(BluetoothBroadcasts.ACTION_BATTERY_LEVEL_CHANGED)
            addAction(BluetoothAdapter.ACTION_STATE_CHANGED)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Only the system sends these; a non-exported receiver still hears it and nobody can spoof a device.
            context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            context.registerReceiver(receiver, filter)
        }
    }

    private fun Intent.bluetoothDevice(): BluetoothDevice? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
        } else {
            @Suppress("DEPRECATION")
            getParcelableExtra(BluetoothDevice.EXTRA_DEVICE) as? BluetoothDevice
        }

    /** Reads name and class under the connect permission; a device that refuses either still counts. */
    private fun BluetoothDevice.snapshot(): BluetoothDeviceSnapshot? {
        val address = try {
            address
        } catch (_: SecurityException) {
            null
        } ?: return null
        val name = try {
            name
        } catch (_: SecurityException) {
            null
        }
        val bluetoothClass = try {
            bluetoothClass
        } catch (_: SecurityException) {
            null
        }
        return BluetoothDeviceSnapshot(
            address = address,
            name = name,
            deviceClass = bluetoothClass?.deviceClass ?: 0,
            majorClass = bluetoothClass?.majorDeviceClass ?: 0,
        )
    }

    private fun seedProfiles(): List<Int> = buildList {
        add(BluetoothProfile.HEADSET)
        add(BluetoothProfile.A2DP)
        add(BluetoothProfile.HID_DEVICE)
        add(BluetoothProfile.HEARING_AID)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            add(BluetoothProfile.LE_AUDIO)
        }
    }

    private companion object {
        const val UNKNOWN_LEVEL = -1
    }
}
