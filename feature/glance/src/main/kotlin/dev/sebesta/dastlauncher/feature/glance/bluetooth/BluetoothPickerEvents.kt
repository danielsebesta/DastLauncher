package dev.sebesta.dastlauncher.feature.glance.bluetooth

import dev.sebesta.dastlauncher.feature.glance.GlanceEvent

internal fun BluetoothPickerEvent.toGlanceEvent(): GlanceEvent = when (this) {
    is BluetoothPickerEvent.Pinned -> GlanceEvent.BluetoothDevicePinned(address)
    is BluetoothPickerEvent.OverrideSaved -> GlanceEvent.BluetoothOverrideSaved(address, override)
    is BluetoothPickerEvent.EnabledChanged -> GlanceEvent.BluetoothEnabledChanged(enabled)
    BluetoothPickerEvent.AccessRequested -> GlanceEvent.BluetoothAccessRequested
    BluetoothPickerEvent.SettingsRequested -> GlanceEvent.BluetoothTapped
}
