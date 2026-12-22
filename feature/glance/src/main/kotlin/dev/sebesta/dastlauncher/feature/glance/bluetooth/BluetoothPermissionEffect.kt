package dev.sebesta.dastlauncher.feature.glance.bluetooth

import android.Manifest
import android.os.Build
import androidx.compose.runtime.Composable
import dev.sebesta.dastlauncher.feature.glance.AskedPermissionEffect
import dev.sebesta.dastlauncher.feature.glance.GlanceEvent

@Composable
internal fun BluetoothPermissionEffect(toAsk: Boolean, onEvent: (GlanceEvent) -> Unit) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
    AskedPermissionEffect(Manifest.permission.BLUETOOTH_CONNECT, toAsk) { granted, canAskAgain, dialogShown ->
        onEvent(GlanceEvent.BluetoothPermissionAnswered(granted, canAskAgain, dialogShown))
    }
}
