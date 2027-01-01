package dev.sebesta.dastlauncher.feature.home.gesture

import android.content.Context
import android.content.Intent
import android.provider.MediaStore
import dev.sebesta.dastlauncher.core.common.tryStartActivity
import dev.sebesta.dastlauncher.data.settings.DastButtonAction
import dev.sebesta.dastlauncher.feature.home.dastbutton.SystemAppIntents

internal class ActionButtonTargets(private val context: Context) {
    fun openCamera(): Boolean = start(Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA))

    fun openSystemApp(action: DastButtonAction): Boolean =
        SystemAppIntents.forLaunch(action).any(::start)

    private fun start(intent: Intent): Boolean =
        context.tryStartActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
}
