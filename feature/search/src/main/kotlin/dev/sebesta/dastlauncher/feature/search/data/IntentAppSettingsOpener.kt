package dev.sebesta.dastlauncher.feature.search.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.core.common.tryStartActivity
import javax.inject.Inject

internal class IntentAppSettingsOpener @Inject constructor(
    @ApplicationContext private val context: Context,
) : AppSettingsOpener {
    override fun open(): Boolean {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", context.packageName, null),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return context.tryStartActivity(intent)
    }
}
