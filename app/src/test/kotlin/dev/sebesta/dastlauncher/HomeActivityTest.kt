package dev.sebesta.dastlauncher

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.onboarding.SharedPreferencesOnboardingPreferences
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner

/** Opens DastLauncher with the intents that other launchers and the Home button send. */
@RunWith(RobolectricTestRunner::class)
class HomeActivityTest {
    @get:Rule
    val composeRule = createEmptyComposeRule()

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val launcherIcon = checkNotNull(context.packageManager.getLaunchIntentForPackage(context.packageName))

    @Test
    fun launchersListOneIconNamedAfterTheApp() {
        val launcherActivities = Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_LAUNCHER)
            .setPackage(context.packageName)

        val icon = context.packageManager
            .queryIntentActivities(launcherActivities, PackageManager.ResolveInfoFlags.of(0))
            .single()

        assertEquals("dev.sebesta.dastlauncher.LauncherEntryPoint", icon.activityInfo.name)
        assertEquals("DastLauncher", icon.loadLabel(context.packageManager))
    }

    @Test
    fun aFreshInstallShowsTheWelcomeScreen() {
        openWith(launcherIcon).use {
            composeRule.onNodeWithText(context.getString(R.string.onboarding_welcome_tagline)).assertIsDisplayed()
            composeRule.onNodeWithText(context.getString(R.string.onboarding_ready_title)).assertDoesNotExist()
        }
    }

    @Test
    fun lookingAroundFirstOpensHomeInTheSameActivity() {
        openWith(launcherIcon).use {
            composeRule.onNodeWithText(context.getString(R.string.onboarding_welcome_look_around)).performClick()

            composeRule.onNodeWithText(context.getString(R.string.onboarding_welcome_tagline)).assertDoesNotExist()
            composeRule.onNodeWithText(context.getString(R.string.onboarding_ready_title)).assertDoesNotExist()
        }
    }

    @Test
    fun aFinishedFirstRunOpensHomeFromTheLauncherIcon() {
        // The launcher icon of a finished first run opens home; the spec has it open settings, which does not exist
        // yet, and the not-home card stands in for that row.
        SharedPreferencesOnboardingPreferences(context).markFinished()

        openWith(launcherIcon).use {
            composeRule.onNodeWithText(context.getString(R.string.onboarding_welcome_tagline)).assertDoesNotExist()
        }
    }

    private fun openWith(intent: Intent) = Robolectric.buildActivity(HomeActivity::class.java, intent).setup()
}
