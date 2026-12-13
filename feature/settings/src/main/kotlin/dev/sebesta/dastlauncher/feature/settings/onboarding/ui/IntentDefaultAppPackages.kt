package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import android.content.Context
import android.content.Intent
import android.provider.MediaStore
import androidx.core.net.toUri
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The system's own defaults for the four jobs the picker suggests, asked of the package manager: the dialer for
 * [Intent.ACTION_DIAL], the messages app for a send-to SMS intent, the camera for
 * [MediaStore.ACTION_IMAGE_CAPTURE] and the browser for the app-browser category. Resolving an intent names the
 * package the user (or the phone maker) chose, whatever it is called.
 */
@Singleton
internal class IntentDefaultAppPackages @Inject constructor(
    @ApplicationContext context: Context,
) : DefaultAppPackages {
    private val packageManager = context.packageManager

    override fun packages(): List<String?> = essentialIntents().map { intent ->
        packageManager.resolveActivity(intent, 0)?.activityInfo?.packageName
    }

    private fun essentialIntents(): List<Intent> = listOf(
        Intent(Intent.ACTION_DIAL),
        Intent(Intent.ACTION_SENDTO, "sms:".toUri()),
        Intent(MediaStore.ACTION_IMAGE_CAPTURE),
        Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_BROWSER),
    )
}
