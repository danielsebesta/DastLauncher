package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import android.content.Context
import android.content.Intent
import android.provider.MediaStore
import androidx.core.net.toUri
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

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
