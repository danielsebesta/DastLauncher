package dev.sebesta.dastlauncher.core.ui.modes

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsRadioRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.ProfileKind
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h720dp-xhdpi")
class ModePreviewButtonTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun previewAndBackDoNotPinTheModeAndConfirmPinsItOnce() {
        val activations = mutableListOf<String>()
        val mode = LauncherMode("work", "Work")
        val app = AppEntry(AppEntryId("mail", ".Main", 0), "Mailbox", ProfileKind.Personal, "M")
        val source = ModePreviewSource(listOf(app), emptyList(), showLabels = true, dimPercent = 25)
        composeRule.setContent {
            DastLauncherTheme {
                SettingsRadioRow(
                    title = mode.name,
                    selected = false,
                    onClick = { activations += mode.id },
                    leadingContent = {
                        ModePreviewButton(mode, source = { source }, onActivate = { activations += it }, icon = {})
                    },
                )
            }
        }

        composeRule.onNodeWithContentDescription("Preview Work").performClick()
        composeRule.onNodeWithText("Mailbox").assertIsDisplayed()
        composeRule.onNodeWithText("Back").performClick()
        composeRule.onNodeWithText("Mailbox").assertDoesNotExist()
        assertEquals(emptyList<String>(), activations)

        composeRule.onNodeWithContentDescription("Preview Work").performClick()
        composeRule.onNodeWithText("Use mode").performClick()
        composeRule.onNodeWithText("Mailbox").assertDoesNotExist()
        assertEquals(listOf(mode.id), activations)
    }
}
