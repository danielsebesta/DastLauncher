package dev.sebesta.dastlauncher.data.apps

import android.content.Context
import android.content.IntentSender
import android.content.pm.LauncherApps
import android.os.Build
import android.os.UserManager
import androidx.annotation.RequiresApi
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The platform calls behind the private-space header. [host] is the activity that is showing home, because an
 * [IntentSender] only starts from one.
 */
@Singleton
internal class AndroidPrivateSpaceActions @Inject constructor(
    @ApplicationContext context: Context,
) : PrivateSpaceActions {
    private val launcherApps = context.getSystemService(LauncherApps::class.java)
    private val userManager = context.getSystemService(UserManager::class.java)

    override val offersSettings: Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.BAKLAVA

    override fun installApps(host: Context, profileSerial: Long): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM) return false
        val sender = marketSender(profileSerial) ?: return false
        return send(host, sender)
    }

    override fun openSettings(host: Context): Boolean {
        if (!offersSettings) return false
        val sender = settingsSender() ?: return false
        return send(host, sender)
    }

    @RequiresApi(Build.VERSION_CODES.VANILLA_ICE_CREAM)
    private fun marketSender(profileSerial: Long): IntentSender? {
        val apps = launcherApps ?: return null
        val user = userManager?.getUserForSerialNumber(profileSerial) ?: return null
        return apps.getAppMarketActivityIntent(null, user)
    }

    @RequiresApi(Build.VERSION_CODES.BAKLAVA)
    private fun settingsSender(): IntentSender? = launcherApps?.privateSpaceSettingsIntent

    private fun send(host: Context, sender: IntentSender): Boolean = try {
        host.startIntentSender(sender, null, 0, 0, 0)
        true
    } catch (_: IntentSender.SendIntentException) {
        false
    } catch (_: SecurityException) {
        false
    }
}
