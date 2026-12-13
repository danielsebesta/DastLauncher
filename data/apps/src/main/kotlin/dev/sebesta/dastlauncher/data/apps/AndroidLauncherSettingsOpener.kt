package dev.sebesta.dastlauncher.data.apps

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/** Starts the settings activity, in the settings task of DastLauncher, or brings that task forward. */
internal class AndroidLauncherSettingsOpener @Inject constructor(
    @ApplicationContext private val context: Context,
) : LauncherSettingsOpener {
    override fun open(): Boolean {
        val intent = Intent()
            .setClassName(context, LauncherSettingsIntent.SETTINGS_ACTIVITY_CLASS)
            .addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP,
            )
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
