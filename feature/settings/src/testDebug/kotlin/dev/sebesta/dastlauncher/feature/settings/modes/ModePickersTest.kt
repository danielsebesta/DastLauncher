package dev.sebesta.dastlauncher.feature.settings.modes

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContract
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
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
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
internal class ModePickersTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val store = InMemoryModesStore()
    private val picture: Uri = "content://pictures/1".toUri()

    @Test
    fun appsTickedForTheModeAreSavedWithItInTheirOrder() {
        openNewMode()
        composeRule.onNodeWithText("Same as on Home").assertIsDisplayed()

        tap("Favorites in this mode")
        tick("Maps")
        tick("Calendar")
        tick("Mail")
        tick("Maps")
        row("Maps").assertIsOff()
        row("Mail").assertIsOn()
        leaveSheet()
        composeRule.onNodeWithText("2 apps").performScrollTo().assertIsDisplayed()
        tap("Save")

        assertEquals(listOf("com.example.calendar", "com.example.mail"), saved().favourites.map { it.packageName })
        assertTrue(saved().hidden.isEmpty())
    }

    @Test
    fun hiddenAppsHaveTheirOwnList() {
        openNewMode()

        tap("Hidden in this mode")
        tick("Mail")
        leaveSheet()
        tap("Save")

        assertEquals(listOf("com.example.mail"), saved().hidden.map { it.packageName })
        assertTrue(saved().favourites.isEmpty())
    }

    @Test
    fun aChosenPictureStaysReadableAndIsSaved() {
        openNewMode()

        tap("Wallpaper")
        composeRule.onNodeWithText("Stays after the mode ends").performScrollTo().assertIsDisplayed()
        tap("Save")

        assertEquals(picture.toString(), saved().wallpaperRef)
        val grant = composeRule.activity.contentResolver.persistedUriPermissions.single()
        assertEquals(picture, grant.uri)
        assertTrue(grant.isReadPermission)
    }

    private fun openNewMode() {
        val viewModel = ModesViewModel(store, NoManualMode)
        composeRule.setContent {
            CompositionLocalProvider(LocalActivityResultRegistryOwner provides PictureChosenAtOnce(picture)) {
                DastLauncherTheme { ModesRoute(viewModel = viewModel, appsOf = { ModeAppsPreviewData }) }
            }
        }
        tap("Add mode")
        composeRule.onNode(hasSetTextAction()).performTextInput("Work")
    }

    private fun tap(text: String) {
        composeRule.onNodeWithText(text).performScrollTo().performClick()
        composeRule.waitForIdle()
    }

    private fun row(label: String) = composeRule.onNode(hasText(label) and isToggleable())

    private fun tick(label: String) {
        row(label).performClick()
        composeRule.waitForIdle()
    }

    private fun leaveSheet() {
        composeRule.onNode(SemanticsMatcher.keyIsDefined(SemanticsActions.Dismiss))
            .performSemanticsAction(SemanticsActions.Dismiss)
        composeRule.waitForIdle()
    }

    private fun saved(): LauncherMode = runBlocking { store.modes.first() }.single()

    private class PictureChosenAtOnce(private val picture: Uri) : ActivityResultRegistryOwner {
        override val activityResultRegistry = object : ActivityResultRegistry() {
            override fun <I, O> onLaunch(
                requestCode: Int,
                contract: ActivityResultContract<I, O>,
                input: I,
                options: ActivityOptionsCompat?,
            ) {
                dispatchResult(requestCode, Activity.RESULT_OK, Intent().setData(picture))
            }
        }
    }

    private object NoManualMode : ModesOverrideStore {
        override val manualModeId = flowOf<String?>(null)

        override suspend fun setManualModeId(modeId: String?) = Unit
    }
}
