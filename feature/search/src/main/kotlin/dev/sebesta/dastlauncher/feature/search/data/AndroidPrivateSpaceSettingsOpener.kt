package dev.sebesta.dastlauncher.feature.search.data

import android.content.Context
import android.content.Intent
import android.provider.Settings
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.core.common.tryStartActivity
import javax.inject.Inject

internal class AndroidPrivateSpaceSettingsOpener @Inject constructor(
    @ApplicationContext private val context: Context,
) : PrivateSpaceSettingsOpener {
    override fun open(): Boolean =
        context.tryStartActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
}
