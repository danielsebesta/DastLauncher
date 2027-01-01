package dev.sebesta.dastlauncher.data.apps

import android.content.Context
import android.content.Intent
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.core.common.tryStartActivity
import javax.inject.Inject

internal class AndroidLauncherSettingsOpener @Inject constructor(
    @ApplicationContext private val context: Context,
) : LauncherSettingsOpener {
    override fun open(): Boolean {
        val intent = Intent()
            .setClassName(context, LauncherSettingsIntent.SETTINGS_ACTIVITY_CLASS)
            .addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP,
            )
        return context.tryStartActivity(intent)
    }
}
