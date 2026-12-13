package dev.sebesta.dastlauncher.feature.search.data

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.data.apps.LauncherSettingsIntent
import javax.inject.Inject

/**
 * Starts the settings activity with the same intent the app list entry uses, in the settings task of their own
 * (settings spec rules 14 and 69). The activity class name is the published contract in [LauncherSettingsIntent].
 */
internal class IntentLauncherSettingsOpener @Inject constructor(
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
