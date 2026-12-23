package dev.sebesta.dastlauncher.feature.glance.bluetooth

import android.bluetooth.BluetoothClass
import dev.sebesta.dastlauncher.core.model.BluetoothDeviceIcon
import dev.sebesta.dastlauncher.core.model.bluetoothIconFor
import dev.sebesta.dastlauncher.data.notifications.CompanionBattery
import java.security.MessageDigest

private const val COMPANION_ADDRESS = "companion-"
private const val ADDRESS_BYTES = 8

internal fun Collection<BluetoothDeviceSnapshot>.withCompanions(
    batteries: List<CompanionBattery>,
    overrides: Map<String, BluetoothDeviceOverride>,
): List<BluetoothDeviceSnapshot> {
    val silentWatch = filter { it.batteryPercent == null && it.isWatch(overrides[it.address]) }.singleOrNull()
    val used = mutableSetOf<CompanionBattery>()
    val known = map { device ->
        val names = listOfNotNull(device.name, overrides[device.address]?.alias)
        val battery = batteries.firstOrNull { battery -> names.any { it.namesTheSameAs(battery.deviceName) } }
            ?: batteries.singleOrNull().takeIf { device == silentWatch }
        battery?.let(used::add)
        device.copy(batteryPercent = device.batteryPercent ?: battery?.percent)
    }
    return known + (batteries - used).map(::companionDevice)
}

private fun companionDevice(battery: CompanionBattery) = BluetoothDeviceSnapshot(
    address = companionAddress(battery.deviceName),
    name = battery.deviceName,
    deviceClass = BluetoothClass.Device.Major.WEARABLE,
    majorClass = BluetoothClass.Device.Major.WEARABLE,
    batteryPercent = battery.percent,
)

private fun companionAddress(name: String): String = MessageDigest.getInstance("SHA-256")
    .digest(name.lowercase().encodeToByteArray())
    .take(ADDRESS_BYTES)
    .joinToString(separator = "", prefix = COMPANION_ADDRESS) { "%02x".format(it) }

private fun BluetoothDeviceSnapshot.isWatch(override: BluetoothDeviceOverride?): Boolean =
    (override?.icon ?: bluetoothIconFor(deviceClass, majorClass, name, override?.alias)) == BluetoothDeviceIcon.Watch

private fun String.namesTheSameAs(other: String): Boolean {
    val mine = trim()
    val theirs = other.trim()
    return mine.isNotEmpty() && theirs.isNotEmpty() &&
        (mine.startsWith(theirs, ignoreCase = true) || theirs.startsWith(mine, ignoreCase = true))
}
