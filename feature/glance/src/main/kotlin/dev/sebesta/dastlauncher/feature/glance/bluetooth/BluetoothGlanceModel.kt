package dev.sebesta.dastlauncher.feature.glance.bluetooth

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.model.BluetoothDeviceIcon
import dev.sebesta.dastlauncher.core.model.bluetoothBatteryPercent
import dev.sebesta.dastlauncher.core.model.bluetoothDisplayName
import dev.sebesta.dastlauncher.core.model.bluetoothIconFor

@Immutable
data class BluetoothDeviceSnapshot(
    val address: String,
    val name: String?,
    val deviceClass: Int,
    val majorClass: Int,
    val batteryPercent: Int? = null,
) {
    override fun toString(): String =
        "BluetoothDeviceSnapshot(nameChars=${name?.length ?: 0}, deviceClass=$deviceClass, " +
            "majorClass=$majorClass, batteryPercent=$batteryPercent)"
}

sealed interface BluetoothBroadcastEvent {
    data class Connected(val device: BluetoothDeviceSnapshot) : BluetoothBroadcastEvent

    data class Disconnected(val address: String) : BluetoothBroadcastEvent {
        override fun toString(): String = "Disconnected"
    }

    data class BatteryChanged(val device: BluetoothDeviceSnapshot, val reportedLevel: Int) : BluetoothBroadcastEvent

    data object AdapterOn : BluetoothBroadcastEvent

    data object AdapterOff : BluetoothBroadcastEvent
}

fun reduceBluetoothDevices(
    current: Map<String, BluetoothDeviceSnapshot>,
    event: BluetoothBroadcastEvent,
): Map<String, BluetoothDeviceSnapshot> = when (event) {
    is BluetoothBroadcastEvent.Connected -> {
        val known = current[event.device.address]
        val merged = if (event.device.batteryPercent == null && known != null) {
            event.device.copy(batteryPercent = known.batteryPercent)
        } else {
            event.device
        }
        current + (merged.address to merged)
    }

    is BluetoothBroadcastEvent.Disconnected -> current - event.address

    is BluetoothBroadcastEvent.BatteryChanged -> {
        val percent = bluetoothBatteryPercent(event.reportedLevel)
        if (percent == null && event.device.address !in current) {
            current
        } else {
            current + (event.device.address to event.device.copy(batteryPercent = percent))
        }
    }

    BluetoothBroadcastEvent.AdapterOn -> current

    BluetoothBroadcastEvent.AdapterOff -> emptyMap()
}

fun bluetoothDevicesAfterReading(
    known: Map<String, BluetoothDeviceSnapshot>,
    found: List<BluetoothDeviceSnapshot>,
): Map<String, BluetoothDeviceSnapshot> = found.associate { device ->
    device.address to device.copy(batteryPercent = device.batteryPercent ?: known[device.address]?.batteryPercent)
}

@Immutable
data class BluetoothDeviceOverride(
    val alias: String? = null,
    val icon: BluetoothDeviceIcon? = null,
) {
    val isEmpty: Boolean get() = alias.isNullOrBlank() && icon == null
}

@Immutable
data class BluetoothGlanceDevice(
    val address: String,
    val displayName: String?,
    val icon: BluetoothDeviceIcon,
    val batteryPercent: Int?,
    val alias: String?,
    val manualIcon: BluetoothDeviceIcon?,
    val pinned: Boolean,
) {
    override fun toString(): String =
        "BluetoothGlanceDevice(nameChars=${displayName?.length ?: 0}, icon=$icon, " +
            "batteryPercent=$batteryPercent, pinned=$pinned)"
}

fun bluetoothGlanceDevices(
    connected: Collection<BluetoothDeviceSnapshot>,
    overrides: Map<String, BluetoothDeviceOverride>,
    pinnedAddress: String?,
): List<BluetoothGlanceDevice> = connected
    .map { device ->
        val override = overrides[device.address]
        BluetoothGlanceDevice(
            address = device.address,
            displayName = bluetoothDisplayName(override?.alias, device.name),
            icon = override?.icon
                ?: bluetoothIconFor(device.deviceClass, device.majorClass, device.name, override?.alias),
            batteryPercent = device.batteryPercent,
            alias = override?.alias?.trim()?.takeIf { it.isNotEmpty() },
            manualIcon = override?.icon,
            pinned = device.address == pinnedAddress,
        )
    }
    .sortedWith(compareBy({ it.displayName?.lowercase() ?: "" }, { it.icon.ordinal }))

fun bluetoothGlanceDevice(
    enabled: Boolean,
    connected: Collection<BluetoothDeviceSnapshot>,
    overrides: Map<String, BluetoothDeviceOverride>,
    pinnedAddress: String?,
): BluetoothGlanceDevice? {
    if (!enabled) return null
    val devices = bluetoothGlanceDevices(connected, overrides, pinnedAddress)
    return if (pinnedAddress != null) {
        devices.firstOrNull { it.pinned }
    } else {
        devices.firstOrNull { it.batteryPercent != null } ?: devices.firstOrNull()
    }
}
