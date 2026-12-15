package dev.sebesta.dastlauncher.pin

import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The system finds the confirmation through the manifest, package by package, the way it sends the request. */
@RunWith(RobolectricTestRunner::class)
class PinRequestActivityTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test
    fun theLauncherHandlesShortcutPinRequests() {
        val names = activitiesFor(LauncherApps.ACTION_CONFIRM_PIN_SHORTCUT)

        assertEquals(listOf("dev.sebesta.dastlauncher.pin.PinRequestActivity"), names)
    }

    /** Widget pins use the same confirmation (app-popup rule 49, widgets section 2.5). */
    @Test
    fun theLauncherHandlesWidgetPinRequests() {
        val names = activitiesFor(LauncherApps.ACTION_CONFIRM_PIN_APPWIDGET)

        assertEquals(listOf("dev.sebesta.dastlauncher.pin.PinRequestActivity"), names)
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
