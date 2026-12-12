package dev.sebesta.dastlauncher

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ApplicationProvider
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
    private val homeButton = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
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
    fun launcherIconOpensSetup() {
        openWith(launcherIcon).use {
            assertSetupIsOpen()
        }
    }

    @Test
    fun homeButtonOpensHome() {
        openWith(homeButton).use {
            assertHomeIsOpen()
        }
    }

    @Test
    fun homeButtonLeavesSetupAndTheIconOpensItAgain() {
        openWith(launcherIcon).use { activity ->
            activity.newIntent(homeButton)
            assertHomeIsOpen()

            activity.newIntent(launcherIcon)
            assertSetupIsOpen()
        }
    }

    private fun openWith(intent: Intent) = Robolectric.buildActivity(HomeActivity::class.java, intent).setup()

    private fun assertSetupIsOpen() {
        composeRule.onNodeWithText(context.getString(R.string.setup_home_role_missing)).assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.home_set_as_home_app)).assertDoesNotExist()
    }

    private fun assertHomeIsOpen() {
        composeRule.onNodeWithText(context.getString(R.string.home_set_as_home_app)).assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.setup_home_role_missing)).assertDoesNotExist()
    }
}
