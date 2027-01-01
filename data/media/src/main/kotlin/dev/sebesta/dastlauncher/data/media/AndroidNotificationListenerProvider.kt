package dev.sebesta.dastlauncher.data.media

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationManagerCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class AndroidNotificationListenerProvider @Inject constructor(
    @ApplicationContext private val context: Context,
) : NotificationListenerProvider {
    override fun listenerComponent(): ComponentName? {
        val service = listenerService() ?: return null
        val enabled = NotificationManagerCompat.getEnabledListenerPackages(context).contains(context.packageName)
        return if (enabled) service else null
    }

    private fun listenerService(): ComponentName? {
        val flags = PackageManager.GET_SERVICES
        val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.getPackageInfo(
                context.packageName,
                PackageManager.PackageInfoFlags.of(flags.toLong()),
            )
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(context.packageName, flags)
        }
        val service = info.services?.firstOrNull {
            it.permission == Manifest.permission.BIND_NOTIFICATION_LISTENER_SERVICE
        } ?: return null
        return ComponentName(context.packageName, service.name)
    }
}
