package dev.sebesta.dastlauncher.pin

import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PinRequestActivityTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test
    fun theLauncherHandlesShortcutPinRequests() {
        val names = activitiesFor(LauncherApps.ACTION_CONFIRM_PIN_SHORTCUT)

        assertEquals(listOf("dev.sebesta.dastlauncher.pin.PinRequestActivity"), names)
    }

    @Test
    fun theLauncherHandlesWidgetPinRequests() {
        val names = activitiesFor(LauncherApps.ACTION_CONFIRM_PIN_APPWIDGET)

        assertEquals(listOf("dev.sebesta.dastlauncher.pin.PinRequestActivity"), names)
    }

    @Test
    fun pinRequestsRunOutsideTheHomeTask() {
        @Suppress("DEPRECATION")
        val info = context.packageManager.getActivityInfo(
            android.content.ComponentName(context, PinRequestActivity::class.java),
            0,
        )

        assertTrue(info.taskAffinity.isNullOrEmpty())
    }

    private fun activitiesFor(action: String): List<String> = context.packageManager
        .queryIntentActivities(
            Intent(action)
                .addCategory(Intent.CATEGORY_DEFAULT)
                .setPackage(context.packageName),
            PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong()),
        )
        .map { it.activityInfo.name }
}
