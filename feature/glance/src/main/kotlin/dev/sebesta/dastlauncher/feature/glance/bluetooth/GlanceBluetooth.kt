package dev.sebesta.dastlauncher.feature.glance.bluetooth

import dev.sebesta.dastlauncher.data.notifications.CompanionBatteries
import dev.sebesta.dastlauncher.feature.glance.GlanceEvent
import dev.sebesta.dastlauncher.feature.glance.GlanceLauncher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

internal class GlanceBluetooth(
    private val source: BluetoothGlanceSource,
    private val companions: CompanionBatteries,
    private val preferences: MutableBluetoothGlancePreferences,
    private val launcher: GlanceLauncher,
    private val scope: CoroutineScope,
    private val onChanged: () -> Unit,
) {
    private var blocked = false
    private var resumed = false

    var permissionToAsk = false
        private set
    var sheetOpen = false
        private set

    fun watch() {
        scope.launch {
            preferences.changes.collect { now ->
                if (!now.enabled) {
                    source.stop(this@GlanceBluetooth)
                } else if (resumed) {
                    source.start(this@GlanceBluetooth)
                }
                onChanged()
            }
        }
        scope.launch { source.devices.collect { onChanged() } }
        scope.launch { source.adapterOn.collect { onChanged() } }
        scope.launch { companions.levels.collect { onChanged() } }
    }

    fun resume() {
        resumed = true
        if (source.permissionGranted()) blocked = false
        if (preferences.enabled) source.start(this)
    }

    fun pause() {
        resumed = false
        source.stop(this)
    }

    fun handle(event: GlanceEvent): Boolean {
        when (event) {
            is GlanceEvent.BluetoothEnabledChanged -> changeEnabled(event.enabled)

            GlanceEvent.BluetoothSheetOpened -> sheetOpen = true

            GlanceEvent.BluetoothSheetClosed -> sheetOpen = false

            GlanceEvent.BluetoothAccessRequested -> if (blocked) launcher.openOwnAppInfo() else permissionToAsk = true

            is GlanceEvent.BluetoothPermissionAnswered -> answer(event)

            is GlanceEvent.BluetoothDevicePinned -> scope.launch { preferences.setPinnedAddress(event.address) }

            is GlanceEvent.BluetoothOverrideSaved ->
                scope.launch { preferences.setOverride(event.address, event.override) }

            else -> return false
        }
        onChanged()
        return true
    }

    fun shownDevice(): BluetoothGlanceDevice? = bluetoothGlanceDevice(
        enabled = preferences.enabled,
        connected = connected(),
        overrides = preferences.overrides,
        pinnedAddress = preferences.pinnedAddress,
    )

    fun sheetState() = BluetoothSheetState(
        enabled = preferences.enabled,
        access = when {
            source.permissionGranted() -> BluetoothAccess.Granted
            blocked -> BluetoothAccess.Blocked
            else -> BluetoothAccess.Missing
        },
        adapterOn = source.adapterOn.value,
        devices = bluetoothGlanceDevices(
            connected = connected(),
            overrides = preferences.overrides,
            pinnedAddress = preferences.pinnedAddress,
        ),
        pinnedAddress = preferences.pinnedAddress,
    )

    private fun connected(): List<BluetoothDeviceSnapshot> {
        val bluetoothWorks = source.permissionGranted() && source.adapterOn.value
        val batteries = if (bluetoothWorks) companions.levels.value else emptyList()
        return source.devices.value.values.withCompanions(batteries, preferences.overrides)
    }

    private fun changeEnabled(enabled: Boolean) {
        scope.launch {
            preferences.setEnabled(enabled)
            if (enabled && !source.permissionGranted()) permissionToAsk = true
            onChanged()
        }
    }

    private fun answer(event: GlanceEvent.BluetoothPermissionAnswered) {
        permissionToAsk = false
        blocked = !event.granted && !event.canAskAgain
        if (blocked && !event.dialogShown) launcher.openOwnAppInfo()
        if (event.granted && preferences.enabled) source.start(this)
    }
}
