package dev.sebesta.dastlauncher

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.feature.settings.onboarding.ui.SharedPreferencesOnboardingPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import dev.sebesta.dastlauncher.feature.settings.R as SettingsR

/** The activity behind DastLauncher's own icon: onboarding first, then settings (settings spec rules 1 and 69). */
@RunWith(RobolectricTestRunner::class)
class SettingsActivityTest {
    @get:Rule
    val composeRule = createEmptyComposeRule()

    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test
    fun launchersListOneIconNamedAfterTheAppThatOpensTheSettingsActivity() {
        val launcherActivities = Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_LAUNCHER)
            .setPackage(context.packageName)

        val icon = context.packageManager
            .queryIntentActivities(launcherActivities, PackageManager.ResolveInfoFlags.of(0))
            .single()

        assertEquals("dev.sebesta.dastlauncher.LauncherEntryPoint", icon.activityInfo.name)
        assertEquals("DastLauncher", icon.loadLabel(context.packageManager))
        assertEquals(SettingsActivity::class.java.name, icon.activityInfo.targetActivity)
    }

    @Test
    fun settingsRunInTheirOwnTask() {
        @Suppress("DEPRECATION")
        val info = context.packageManager.getActivityInfo(
            android.content.ComponentName(context, SettingsActivity::class.java),
            0,
        )

        assertEquals("dev.sebesta.dastlauncher.settings", info.taskAffinity)
    }

    @Test
    fun aFreshInstallShowsTheWelcomeScreen() {
        open().use {
            composeRule.onNodeWithText(
                context.getString(SettingsR.string.onboarding_welcome_tagline),
            ).assertIsDisplayed()
            composeRule.onNodeWithText(context.getString(SettingsR.string.settings_title)).assertDoesNotExist()
        }
    }

    @Test
    fun aFinishedFirstRunOpensSettingsOnTheirRoot() {
        SharedPreferencesOnboardingPreferences(context).markFinished()

        open().use {
            composeRule.onNodeWithText(context.getString(SettingsR.string.settings_title)).assertIsDisplayed()
            composeRule.onNodeWithText(
                context.getString(SettingsR.string.onboarding_welcome_tagline),
            ).assertDoesNotExist()
        }
    }

    @Test
    fun lookingAroundFirstOpensHomeAndLeavesTheWelcomeScreen() {
        open().use { controller ->
            composeRule.onNodeWithText(
                context.getString(SettingsR.string.onboarding_welcome_look_around),
            ).performScrollTo().performClick()

            val started = shadowOf(controller.get()).nextStartedActivity
            assertEquals(HomeActivity::class.java.name, started.component?.className)
            assertTrue(controller.get().isFinishing)
        }
    }

    private fun open() = Robolectric.buildActivity(SettingsActivity::class.java).setup()
}
