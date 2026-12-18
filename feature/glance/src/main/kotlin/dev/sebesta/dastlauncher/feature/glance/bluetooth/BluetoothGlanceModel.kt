package dev.sebesta.dastlauncher.feature.glance.bluetooth

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.model.BluetoothDeviceIcon
import dev.sebesta.dastlauncher.core.model.bluetoothBatteryPercent
import dev.sebesta.dastlauncher.core.model.bluetoothDisplayName
import dev.sebesta.dastlauncher.core.model.bluetoothIconFor

/**
 * One connected Bluetooth device as the platform reported it, kept in memory only. The [address] is the
 * on-device key for the user's alias and icon choice; it and the advertised [name] are personal data and
 * never reach a backup or a log, which is why [toString] prints neither.
 *
 * @property batteryPercent the last reported charge, or null while it is unknown; unknown is hidden, never 0 %.
 */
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

/** What one Bluetooth broadcast means for the connected set; the receiver maps intents onto these. */
sealed interface BluetoothBroadcastEvent {
    /** A device connected (or was found connected at start); [device] replaces any older reading of it. */
    data class Connected(val device: BluetoothDeviceSnapshot) : BluetoothBroadcastEvent

    /** A device disconnected; only its address is needed to drop it. */
    data class Disconnected(val address: String) : BluetoothBroadcastEvent {
        override fun toString(): String = "Disconnected"
    }

    /**
     * A battery reading for [device]. [reportedLevel] is the raw extra: -1 (or anything outside 0..100)
     * means unknown and hides the percent instead of showing 0 %.
     */
    data class BatteryChanged(val device: BluetoothDeviceSnapshot, val reportedLevel: Int) : BluetoothBroadcastEvent

    /** The adapter went off, so nothing can stay connected. */
    data object AdapterOff : BluetoothBroadcastEvent
}

/**
 * Folds [event] into the connected set. A battery reading for a device not seen connecting still counts:
 * the broadcast names the device, and a launcher that started after the connection would otherwise drop
 * the one reading it gets. A reconnect keeps the last known percent until a fresh reading replaces it,
 * because connecting does not make a known charge unknown.
 */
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
        val device = event.device.copy(batteryPercent = bluetoothBatteryPercent(event.reportedLevel))
        current + (device.address to device)
    }

    BluetoothBroadcastEvent.AdapterOff -> emptyMap()
}

/**
 * The user's own per-device choices: an [alias] to show instead of the advertised name and a manual
 * [icon] that wins over the device-class mapping. Either may be absent; both absent means no override.
 * Stored on the device keyed by address; a backup may carry the alias and icon only, never the address
 * or the advertised name, so these values are deliberately not part of the backup export today (without
 * the address they could not be reattached to a device on another phone).
 */
@Immutable
data class BluetoothDeviceOverride(
    val alias: String? = null,
    val icon: BluetoothDeviceIcon? = null,
) {
    val isEmpty: Boolean get() = alias.isNullOrBlank() && icon == null
}

/** One connected device ready to draw: resolved name, icon and percent, plus whether it is the pinned one. */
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

/** Resolves every connected device for the picker, in a stable order that does not jump between readings. */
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
            icon = override?.icon ?: bluetoothIconFor(device.deviceClass, device.majorClass, device.name),
            batteryPercent = device.batteryPercent,
            alias = override?.alias?.trim()?.takeIf { it.isNotEmpty() },
            manualIcon = override?.icon,
            pinned = device.address == pinnedAddress,
        )
    }
    .sortedWith(compareBy({ it.displayName?.lowercase() ?: "" }, { it.icon.ordinal }))

/**
 * The one device the glance row shows, or null when the row collapses: the feature is off, nothing is
 * connected, or the pinned device is not connected. Pinning is explicit, so a pinned device that leaves
 * hides the row instead of silently swapping in another device; unpinned, the first device in the
 * stable picker order shows.
 */
fun bluetoothGlanceDevice(
    enabled: Boolean,
    connected: Collection<BluetoothDeviceSnapshot>,
    overrides: Map<String, BluetoothDeviceOverride>,
    pinnedAddress: String?,
): BluetoothGlanceDevice? {
    if (!enabled) return null
    val devices = bluetoothGlanceDevices(connected, overrides, pinnedAddress)
    return if (pinnedAddress != null) devices.firstOrNull { it.pinned } else devices.firstOrNull()
}
