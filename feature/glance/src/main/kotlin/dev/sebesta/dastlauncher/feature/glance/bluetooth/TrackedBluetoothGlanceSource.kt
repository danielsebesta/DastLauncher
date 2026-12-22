package dev.sebesta.dastlauncher.feature.glance.bluetooth

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class TrackedBluetoothGlanceSource(
    private val platform: BluetoothPlatform,
    dispatcher: CoroutineDispatcher,
) : BluetoothGlanceSource {
    private val scope = CoroutineScope(SupervisorJob() + dispatcher)
    private val owners = mutableSetOf<Any>()
    private val connected = MutableStateFlow<Map<String, BluetoothDeviceSnapshot>>(emptyMap())
    private val adapter = MutableStateFlow(false)
    private var listening: AutoCloseable? = null
    private var reading: Job? = null

    override val devices: StateFlow<Map<String, BluetoothDeviceSnapshot>> = connected.asStateFlow()

    override val adapterOn: StateFlow<Boolean> = adapter.asStateFlow()

    override fun permissionGranted(): Boolean = platform.permissionGranted()

    override fun start(owner: Any) {
        owners += owner
        if (!platform.permissionGranted()) {
            stopListening()
            connected.value = emptyMap()
            return
        }
        if (listening == null) listening = platform.listen(::onEvent)
        readConnected()
    }

    override fun stop(owner: Any) {
        owners -= owner
        if (owners.isEmpty()) stopListening()
    }

    private fun stopListening() {
        reading?.cancel()
        reading = null
        listening?.close()
        listening = null
    }

    private fun onEvent(event: BluetoothBroadcastEvent) {
        if (event == BluetoothBroadcastEvent.AdapterOn) {
            readConnected()
            return
        }
        if (event == BluetoothBroadcastEvent.AdapterOff) {
            reading?.cancel()
            adapter.value = false
        }
        connected.update { reduceBluetoothDevices(it, event) }
    }

    private fun readConnected() {
        reading?.cancel()
        reading = scope.launch {
            try {
                val on = platform.adapterOn()
                adapter.value = on
                val found = if (on) platform.connectedDevices() else emptyList()
                connected.update { known -> bluetoothDevicesAfterReading(known, found) }
            } catch (_: SecurityException) {
                connected.value = emptyMap()
            }
        }
    }
}
