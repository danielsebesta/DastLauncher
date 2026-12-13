package dev.sebesta.dastlauncher.feature.search.data

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.IntentSender
import android.content.pm.LauncherApps
import android.os.Build
import android.provider.Settings
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/**
 * Opens the system Private Space settings: the platform's own intent where the API offers one (Android 16+),
 * the system settings home as the fallback on Android 15, where a space is set up (app index rule 55). The
 * platform hands back an [IntentSender], which only an activity can send, so the application context unwraps
 * to the current activity when there is one and the settings home otherwise.
 */
internal class AndroidPrivateSpaceSettingsOpener @Inject constructor(
    @ApplicationContext private val context: Context,
) : PrivateSpaceSettingsOpener {
    override fun open(): Boolean {
        val sender = privateSpaceIntentSender()
        if (sender != null) {
            val activity = findActivity(context)
            if (activity != null) {
                return try {
                    activity.startIntentSender(sender, null, 0, 0, 0)
                    true
                } catch (_: IntentSender.SendIntentException) {
                    false
                } catch (_: SecurityException) {
                    false
                }
            }
        }
        return openSettingsHome()
    }

    private fun openSettingsHome(): Boolean {
        val intent = Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: SecurityException) {
            false
        }
    }

    private fun privateSpaceIntentSender(): IntentSender? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.BAKLAVA) return null
        val launcherApps = context.getSystemService(LauncherApps::class.java) ?: return null
        return launcherApps.privateSpaceSettingsIntent
    }

    private fun findActivity(start: Context): Activity? {
        var current: Context? = start
        while (current is ContextWrapper) {
            if (current is Activity) return current
            current = current.baseContext
        }
        return null
    }
}
