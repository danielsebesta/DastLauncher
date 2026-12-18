package dev.sebesta.dastlauncher.feature.home.gesture

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.MediaStore
import dev.sebesta.dastlauncher.data.settings.DastButtonAction
import dev.sebesta.dastlauncher.feature.home.dastbutton.SystemAppIntents

/**
 * Where the Dast Button's intent actions go. The camera is the default still-image camera, resolved by the system
 * from `MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA`; the calculator, alarms, calendar and assistant are the defaults
 * [SystemAppIntents] names.
 */
internal class ActionButtonTargets(private val context: Context) {
    /** Returns false when no app takes the camera intent, so home can say so. */
    fun openCamera(): Boolean = start(Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA))

    /** Returns false when no app takes any of [action]'s system intents, so home can say so. */
    fun openSystemApp(action: DastButtonAction): Boolean =
        SystemAppIntents.forLaunch(action).any(::start)

    private fun start(intent: Intent): Boolean = try {
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        true
    } catch (_: ActivityNotFoundException) {
        false
    } catch (_: SecurityException) {
        false
    }
}
