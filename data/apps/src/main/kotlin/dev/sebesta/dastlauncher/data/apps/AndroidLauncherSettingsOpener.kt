package dev.sebesta.dastlauncher.data.apps

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/** Starts the single activity with [LauncherSettingsIntent.EXTRA_OPEN_SETTINGS], in DastLauncher's own task. */
internal class AndroidLauncherSettingsOpener @Inject constructor(
    @ApplicationContext private val context: Context,
) : LauncherSettingsOpener {
    override fun open(): Boolean {
        val intent = Intent()
            .setClassName(context, LauncherSettingsIntent.HOME_ACTIVITY_CLASS)
            .putExtra(LauncherSettingsIntent.EXTRA_OPEN_SETTINGS, true)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: SecurityException) {
            false
        }
    }
}
