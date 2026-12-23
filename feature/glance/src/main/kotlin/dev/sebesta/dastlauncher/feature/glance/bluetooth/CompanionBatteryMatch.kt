package dev.sebesta.dastlauncher.feature.glance.bluetooth

import dev.sebesta.dastlauncher.core.model.BluetoothDeviceIcon
import dev.sebesta.dastlauncher.core.model.bluetoothIconFor
import dev.sebesta.dastlauncher.data.notifications.CompanionBattery

internal fun Collection<BluetoothDeviceSnapshot>.withCompanionBatteries(
    batteries: List<CompanionBattery>,
    overrides: Map<String, BluetoothDeviceOverride>,
): List<BluetoothDeviceSnapshot> {
    if (batteries.isEmpty()) return toList()
    val silentWatch = filter { it.batteryPercent == null && it.isWatch(overrides[it.address]) }.singleOrNull()
    return map { device ->
        val names = listOfNotNull(device.name, overrides[device.address]?.alias)
        val battery = batteries.firstOrNull { battery -> names.any { it.namesTheSameAs(battery.deviceName) } }
            ?: batteries.singleOrNull().takeIf { device == silentWatch }
        device.copy(batteryPercent = device.batteryPercent ?: battery?.percent)
    }
}

private fun BluetoothDeviceSnapshot.isWatch(override: BluetoothDeviceOverride?): Boolean =
    (override?.icon ?: bluetoothIconFor(deviceClass, majorClass, name, override?.alias)) == BluetoothDeviceIcon.Watch

private fun String.namesTheSameAs(other: String): Boolean {
    val mine = trim()
    val theirs = other.trim()
    return mine.isNotEmpty() && theirs.isNotEmpty() &&
        (mine.startsWith(theirs, ignoreCase = true) || theirs.startsWith(mine, ignoreCase = true))
}
