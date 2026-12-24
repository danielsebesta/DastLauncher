package dev.sebesta.dastlauncher.feature.settings.modes

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContract
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.core.app.ActivityOptionsCompat
import androidx.core.net.toUri
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.data.library.InMemoryModesStore
import dev.sebesta.dastlauncher.data.settings.ModesOverrideStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
internal class ModeDraftRestorationTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val restoration by lazy { StateRestorationTester(composeRule) }
    private val store = InMemoryModesStore()
    private val gallery = SlowGallery()

    @Before
    fun openANewMode() {
        val viewModel = ModesViewModel(store, NoManualMode)
        restoration.setContent {
            CompositionLocalProvider(LocalActivityResultRegistryOwner provides gallery) {
                DastLauncherTheme { ModesRoute(viewModel = viewModel, appsOf = { ModeAppsPreviewData }) }
            }
        }
        tap("Add mode")
        composeRule.onNode(hasSetTextAction()).performTextInput("Work")
        composeRule.waitForIdle()
    }

    @Test
    fun turningThePhoneKeepsTheUnsavedMode() {
        restoration.emulateSavedInstanceStateRestore()

        composeRule.onNodeWithText("Work").assertIsDisplayed()
        tap("Save")
        assertEquals("Work", saved().name)
    }

    @Test
    fun aPictureThatArrivesAfterTurningThePhoneIsKept() {
        tap("Wallpaper")
        restoration.emulateSavedInstanceStateRestore()

        composeRule.runOnIdle { gallery.choose("content://media/picture/1".toUri()) }
        tap("Save")

        assertEquals("content://media/picture/1", saved().wallpaperRef)
    }

    @Test
    fun theOpenListOfAppsAndItsTicksStay() {
        tap("Favorites in this mode")
        row("Maps").performClick()
        restoration.emulateSavedInstanceStateRestore()

        row("Maps").assertIsOn()
    }

    private fun row(label: String) = composeRule.onNode(hasText(label) and isToggleable())

    private fun tap(text: String) {
        composeRule.onNodeWithText(text).performScrollTo().performClick()
        composeRule.waitForIdle()
    }

    private fun saved(): LauncherMode = runBlocking { store.modes.first() }.single()

    private class SlowGallery : ActivityResultRegistryOwner {
        private var asked = 0

        override val activityResultRegistry = object : ActivityResultRegistry() {
            override fun <I, O> onLaunch(
                requestCode: Int,
                contract: ActivityResultContract<I, O>,
                input: I,
                options: ActivityOptionsCompat?,
            ) {
                asked = requestCode
            }
        }

        fun choose(picture: Uri) {
            activityResultRegistry.dispatchResult(asked, Activity.RESULT_OK, Intent().setData(picture))
        }
    }

    private object NoManualMode : ModesOverrideStore {
        override val manualModeId = flowOf<String?>(null)

        override suspend fun setManualModeId(modeId: String?) = Unit
    }
}
