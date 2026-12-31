package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.rightClick
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import dev.sebesta.dastlauncher.feature.home.data.RowNotifications
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xxhdpi")
class AppRowKeysTest {
    @get:Rule
    val compose = createComposeRule()

    private val messages = PreviewData.favourites.first { it.label == "Messages" }
    private val launched = mutableListOf<AppEntry>()
    private val popups = mutableListOf<AppEntry>()
    private val options = mutableListOf<AppEntry>()
    private val popupOpen = mutableStateOf(false)
    private var inputMode: InputModeManager? = null

    @Composable
    private fun Row() {
        inputMode = LocalInputModeManager.current
        AppRow(
            app = messages,
            layer = RowLayer.AppList,
            environment = RowEnvironment(
                thumbSide = ThumbSide.Right,
                bounds = RowBoundsRegistry(),
                swipe = RowSwipeState(androidx.compose.runtime.rememberCoroutineScope()),
                highlighted = remember { mutableStateOf(null) },
                notifications = remember { mutableStateOf(RowNotifications.None) },
                onLaunch = { app, _ -> launched += app },
                onPreviewOpen = { _, _, _ -> },
                onPreviewDismiss = {},
                onOptions = { options += it },
                onFolder = {},
                onRowPopup = { app, _ ->
                    popups += app
                    popupOpen.value = true
                },
                popupOpen = { popupOpen.value },
            ),
            alpha = { 1f },
        )
    }

    private fun showFocused() {
        compose.setContent { DastLauncherTheme { Row() } }
        compose.runOnUiThread { inputMode?.requestInputMode(InputMode.Keyboard) }
        compose.onNodeWithText(messages.label).performSemanticsAction(SemanticsActions.RequestFocus)
    }

    @Test
    fun enterAndTheDpadCentreLaunchTheApp() {
        showFocused()

        compose.onNodeWithText(messages.label).performKeyInput {
            keyDown(Key.Enter)
            keyUp(Key.Enter)
            keyDown(Key.DirectionCenter)
            keyUp(Key.DirectionCenter)
        }

        assertEquals(listOf(messages, messages), launched)
        assertEquals(emptyList<AppEntry>(), popups)
    }

    @Test
    fun shiftEnterOpensTheRowPopupInsteadOfLaunching() {
        showFocused()

        compose.onNodeWithText(messages.label).performKeyInput {
            keyDown(Key.ShiftLeft)
            keyDown(Key.Enter)
            keyUp(Key.Enter)
            keyUp(Key.ShiftLeft)
        }

        assertEquals(listOf(messages), popups)
        assertEquals(emptyList<AppEntry>(), launched)
    }

    @Test
    fun theMenuKeyAndGamepadXAlsoOpenTheRowPopup() {
        showFocused()

        compose.onNodeWithText(messages.label).performKeyInput {
            keyDown(Key.Menu)
            keyUp(Key.Menu)
            keyDown(Key.ButtonX)
            keyUp(Key.ButtonX)
        }

        assertEquals(listOf(messages, messages), popups)
        assertEquals(emptyList<AppEntry>(), launched)
    }

    @Test
    fun aRightClickOpensTheRowPopupAndALeftClickLaunches() {
        compose.setContent { DastLauncherTheme { Row() } }

        compose.onNodeWithText(messages.label).performMouseInput { rightClick() }
        assertEquals(listOf(messages), popups)
        assertEquals(emptyList<AppEntry>(), launched)

        compose.onNodeWithText(messages.label).performMouseInput { click() }
        assertEquals(listOf(messages), launched)
    }

    @Test
    fun aLongPressFromAScreenReaderOpensTheAppOptions() {
        compose.setContent { DastLauncherTheme { Row() } }

        compose.onNodeWithText(messages.label).performSemanticsAction(SemanticsActions.OnLongClick)

        assertEquals(listOf(messages), options)
        assertEquals(emptyList<AppEntry>(), launched)
    }

    @Test
    fun theRowHasTheFocusAgainWhenItsPopupCloses() {
        compose.setContent {
            DastLauncherTheme {
                Column {
                    Row()
                    Box(Modifier.size(48.dp).testTag("popup").clickable {})
                }
            }
        }
        compose.runOnUiThread { inputMode?.requestInputMode(InputMode.Keyboard) }
        val row = compose.onNodeWithText(messages.label)
        row.performSemanticsAction(SemanticsActions.RequestFocus)
        row.performKeyInput {
            keyDown(Key.Menu)
            keyUp(Key.Menu)
        }
        compose.waitForIdle()
        compose.onNodeWithTag("popup").performSemanticsAction(SemanticsActions.RequestFocus)
        compose.onNodeWithTag("popup").assertIsFocused()

        popupOpen.value = false
        compose.waitForIdle()

        row.assertIsFocused()
    }
}
