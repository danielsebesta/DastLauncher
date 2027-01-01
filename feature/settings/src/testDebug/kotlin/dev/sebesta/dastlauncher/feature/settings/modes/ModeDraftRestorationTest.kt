package dev.sebesta.dastlauncher.feature.settings.modes

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.ModeBackground
import dev.sebesta.dastlauncher.data.library.InMemoryModesStore
import dev.sebesta.dastlauncher.feature.settings.fakes.DoNotDisturbOff
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeActiveFocusMode
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeModesOverrideStore
import dev.sebesta.dastlauncher.feature.settings.fakes.FixedPauseSettings
import kotlinx.coroutines.flow.first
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

    @Before
    fun openANewMode() {
        val viewModel = ModesViewModel(
            store,
            FakeModesOverrideStore(),
            FakeActiveFocusMode(),
            DoNotDisturbOff,
            FixedPauseSettings,
        )
        restoration.setContent {
            DastLauncherTheme { ModesRoute(viewModel = viewModel, appsOf = { ModeAppsPreviewData }) }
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
    fun turningThePhoneKeepsTheSelectedBackground() {
        tap("Background")
        tap("Pure black")
        restoration.emulateSavedInstanceStateRestore()

        composeRule.onNodeWithText("Pure black").assertIsDisplayed()
        tap("Save")
        assertEquals(ModeBackground.Black, saved().background)
    }

    @Test
    fun theOpenListOfAppsAndItsTicksStay() {
        tap("Favorites in this mode")
        row("Maps").performClick()
        restoration.emulateSavedInstanceStateRestore()

        row("Maps").assertIsOn()
    }

    @Test
    fun theNameKeepsTheFocusWhileTyping() {
        val name = composeRule.onNode(hasSetTextAction())
        name.performTextClearance()
        name.performTextInput("W")
        composeRule.waitForIdle()
        name.assertIsFocused()

        name.performTextInput("ork")
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Work").assertIsFocused()
    }

    private fun row(label: String) = composeRule.onNode(hasText(label) and isToggleable())

    private fun tap(text: String) {
        composeRule.onNodeWithText(text).performScrollTo().performClick()
        composeRule.waitForIdle()
    }

    private fun saved(): LauncherMode = runBlocking { store.modes.first() }.single()
}
