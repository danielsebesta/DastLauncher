package dev.sebesta.dastlauncher.feature.settings.onboarding.wizard

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.data.notifications.InstallSource
import dev.sebesta.dastlauncher.data.notifications.NotificationAccess
import dev.sebesta.dastlauncher.data.usage.ScreenTime
import dev.sebesta.dastlauncher.feature.glance.MutableGlancePreferences
import dev.sebesta.dastlauncher.feature.glance.bluetooth.MutableBluetoothGlancePreferences
import kotlinx.coroutines.flow.first
import javax.inject.Inject

internal class SystemLauncherAccess @Inject constructor(
    @ApplicationContext private val context: Context,
    private val notifications: NotificationAccess,
    private val screenTime: ScreenTime,
    private val installSource: InstallSource,
    private val glance: MutableGlancePreferences,
    private val bluetooth: MutableBluetoothGlancePreferences,
) : LauncherAccess {
    override val kinds: List<AccessKind> =
        AccessKind.entries.filter { it != AccessKind.Bluetooth || Build.VERSION.SDK_INT >= Build.VERSION_CODES.S }

    override fun guide(kind: AccessKind): RestrictedGuide {
        val since = when (kind) {
            AccessKind.Notifications -> Build.VERSION_CODES.TIRAMISU
            AccessKind.Usage -> Build.VERSION_CODES.VANILLA_ICE_CREAM
            AccessKind.Calendar, AccessKind.Bluetooth -> return RestrictedGuide.NotNeeded
        }
        return when {
            Build.VERSION.SDK_INT < since -> RestrictedGuide.NotNeeded
            installSource.isOutsideStore() -> RestrictedGuide.Likely
            else -> RestrictedGuide.Offered
        }
    }

    override suspend fun granted(): Set<AccessKind> {
        notifications.refresh()
        return kinds.filterTo(mutableSetOf()) { isGranted(it) }
    }

    override suspend fun turnOn(kind: AccessKind) = switch(kind, on = true)

    override suspend fun turnOff(kind: AccessKind) = switch(kind, on = false)

    private suspend fun isGranted(kind: AccessKind): Boolean = when (kind) {
        AccessKind.Notifications -> notifications.granted.first()

        AccessKind.Usage -> screenTime.hasUsageAccess()

        AccessKind.Calendar -> holds(Manifest.permission.READ_CALENDAR)

        AccessKind.Bluetooth ->
            Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
                holds(Manifest.permission.BLUETOOTH_CONNECT)
    }

    private fun holds(permission: String): Boolean =
        context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED

    private suspend fun switch(kind: AccessKind, on: Boolean) {
        when (kind) {
            AccessKind.Calendar -> glance.setNextEvent(on)
            AccessKind.Bluetooth -> bluetooth.setEnabled(on)
            AccessKind.Notifications, AccessKind.Usage -> Unit
        }
    }
}
