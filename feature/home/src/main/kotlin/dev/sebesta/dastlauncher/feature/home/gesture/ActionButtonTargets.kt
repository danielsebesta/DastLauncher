package dev.sebesta.dastlauncher.feature.home.gesture

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import android.provider.Settings

/**
 * Where the action button's camera action and its long-press go. The camera is the default still-image camera,
 * resolved by the system from `MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA`; the long-press opens DastLauncher's
 * app details until the settings screen with the button's group exists.
 */
internal class ActionButtonTargets(private val context: Context) {
    /** Returns false when no app takes the camera intent, so home can say so. */
    fun openCamera(): Boolean = start(Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA))

    fun openButtonSettings(): Boolean = start(
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null)),
    )

    private fun start(intent: Intent): Boolean = try {
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        true
    } catch (_: ActivityNotFoundException) {
        false
    } catch (_: SecurityException) {
        false
    }
}
