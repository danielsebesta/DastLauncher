package dev.sebesta.dastlauncher

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.PixelFormat
import android.os.Looper
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.feature.settings.onboarding.ui.SharedPreferencesOnboardingPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import dev.sebesta.dastlauncher.feature.settings.R as SettingsR

@RunWith(RobolectricTestRunner::class)
class HomeActivityTest {
    @get:Rule
    val composeRule = createEmptyComposeRule()

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)

    @Test
    fun homeCarriesNoLauncherIcon() {
        val launcherActivities = Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_LAUNCHER)
            .setPackage(context.packageName)

        val names = context.packageManager
            .queryIntentActivities(launcherActivities, PackageManager.ResolveInfoFlags.of(0))
            .map { it.activityInfo.name }

        assertEquals(listOf("dev.sebesta.dastlauncher.LauncherEntryPoint"), names)
    }

    @Test
    fun theHomeIntentOpensHomeWithoutTheWelcomeScreen() {
        Robolectric.buildActivity(HomeActivity::class.java, homeIntent).setup().use { controller ->
            composeRule.onNodeWithText(
                context.getString(SettingsR.string.wizard_welcome_title),
            ).assertDoesNotExist()
            assertNull(shadowOf(controller.get()).nextStartedActivity)
        }
    }

    @Test
    fun becomingTheHomeAppBeforeTheWizardEndsOpensTheWizard() {
        holdTheHomeRole()
        Robolectric.buildActivity(HomeActivity::class.java, homeIntent).setup().use { controller ->
            assertOpensTheWizardAndEnds(controller.get())
        }
    }

    @Test
    fun pressingHomeBeforeTheWizardEndsBringsItBack() {
        Robolectric.buildActivity(HomeActivity::class.java, homeIntent).setup().use { controller ->
            holdTheHomeRole()

            controller.newIntent(homeIntent)

            assertOpensTheWizardAndEnds(controller.get())
        }
    }

    private fun assertOpensTheWizardAndEnds(home: HomeActivity) {
        composeRule.waitUntil(timeoutMillis = WIZARD_TIMEOUT_MILLIS) {
            shadowOf(Looper.getMainLooper()).idle()
            home.isFinishing
        }
        assertEquals(SettingsActivity::class.java.name, shadowOf(home).nextStartedActivity?.component?.className)
    }

    @Test
    fun aFinishedFirstRunOpensNoWizard() {
        SharedPreferencesOnboardingPreferences(context).markFinished()
        holdTheHomeRole()

        Robolectric.buildActivity(HomeActivity::class.java, homeIntent).setup().use { controller ->
            assertNull(shadowOf(controller.get()).nextStartedActivity)
        }
    }

    @Test
    fun backLeavesAHomeThatIsOnlyBeingTried() {
        SharedPreferencesOnboardingPreferences(context).markFinished()

        Robolectric.buildActivity(HomeActivity::class.java, homeIntent).setup().use { controller ->
            composeRule.waitUntil(timeoutMillis = WIZARD_TIMEOUT_MILLIS) {
                shadowOf(Looper.getMainLooper()).idle()
                controller.get().onBackPressedDispatcher.onBackPressed()
                controller.get().isFinishing
            }
        }
    }

    @Test
    fun backOnHomeAtRestKeepsTheActivity() {
        SharedPreferencesOnboardingPreferences(context).markFinished()
        holdTheHomeRole()

        Robolectric.buildActivity(HomeActivity::class.java, homeIntent).setup().use { controller ->
            controller.get().onBackPressedDispatcher.onBackPressed()
            shadowOf(Looper.getMainLooper()).idle()

            assertFalse(controller.get().isFinishing)
        }
    }

    @Test
    fun theWindowIsTransparentOverTheWallpaper() {
        Robolectric.buildActivity(HomeActivity::class.java, homeIntent).setup().use { controller ->
            val activity = controller.get()
            val attributes = activity.theme.obtainStyledAttributes(
                intArrayOf(android.R.attr.windowShowWallpaper, android.R.attr.windowIsFloating),
            )
            val background = activity.window.decorView.background

            assertTrue("the window shows the wallpaper", attributes.getBoolean(0, false))
            assertTrue(
                "the window background is opaque",
                background == null || background.opacity == PixelFormat.TRANSPARENT,
            )
            attributes.recycle()
        }
    }

    private fun holdTheHomeRole() {
        shadowOf(context.getSystemService(RoleManager::class.java)).addHeldRole(RoleManager.ROLE_HOME)
    }

    private companion object {
        const val WIZARD_TIMEOUT_MILLIS = 5_000L
    }
}
