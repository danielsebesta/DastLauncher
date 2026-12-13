package dev.sebesta.dastlauncher.feature.search.ui

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.testing.assertMinTouchTargetHeight
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/**
 * F-17 / WP-9: the field is a Material 3 search bar input on the search bar container. The placeholder is the
 * empty hint and the typed query is exposed as editable text: the search-field label override is gone, so the
 * editable text always holds the query itself. (Material 3's input additionally describes its own node as
 * "Search" internally; that description is a separate semantics property and does not replace the editable
 * text.) Back, clear, Esc and the keyboard action keep their behaviour.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
internal class SearchFieldTest {
    @get:Rule
    val composeRule = createComposeRule()

    private var fieldState: TextFieldState? = null
    private var enterCount = 0
    private var closeCount = 0

    private fun show(initialText: String = "", focusRequester: FocusRequester? = null) {
        enterCount = 0
        closeCount = 0
        composeRule.setContent {
            val state = rememberTextFieldState(initialText)
            fieldState = state
            if (focusRequester != null) {
                LaunchedEffect(Unit) { focusRequester.requestFocus() }
            }
            SearchPreviewTheme {
                SearchField(
                    fieldState = state,
                    onEnter = { enterCount++ },
                    onClose = { closeCount++ },
                    modifier = if (focusRequester == null) Modifier else Modifier.focusRequester(focusRequester),
                )
            }
        }
        composeRule.waitForIdle()
    }

    private fun editableNode() = composeRule.onNode(hasSetTextAction(), useUnmergedTree = true)

    private fun editableText(): String {
        val config = editableNode().fetchSemanticsNode().config
        val text = config[SemanticsProperties.EditableText].text
        val description = config.getOrNull(SemanticsProperties.ContentDescription)
        // The Material 3 input describes its node as "Search" itself; what F-17 protects is that this
        // description does not replace the query, so the editable text below must still be the typed text.
        assertTrue(
            "unexpected contentDescription on the editable node: $description",
            description == null || description == listOf("Search"),
        )
        return text
    }

    @Test
    fun placeholderIsVisibleWhenEmpty() {
        show()

        composeRule.onNodeWithText("Search").assertIsDisplayed()
        assertEquals("", editableText())
    }

    @Test
    fun typedTextIsExposedAsEditableTextWithoutSearchOverride() {
        show()

        editableNode().performTextInput("maps")
        composeRule.waitForIdle()

        assertEquals("maps", editableText())
        composeRule.onNodeWithText("Search").assertDoesNotExist()
        composeRule.onNodeWithText("maps").assertIsDisplayed()
    }

    @Test
    fun clearButtonClearsTheText() {
        show("maps")

        composeRule.onNodeWithContentDescription("Clear text").performClick()
        composeRule.waitForIdle()

        assertEquals("", fieldState?.text.toString())
        assertEquals("", editableText())
        composeRule.onNodeWithText("Search").assertIsDisplayed()
    }

    @Test
    fun closeButtonClosesSearch() {
        show("maps")

        composeRule.onNodeWithContentDescription("Close search").performClick()

        assertEquals(1, closeCount)
    }

    @Test
    fun escapeClearsTextFirstAndThenCloses() {
        show("maps")
        editableNode().requestFocus()
        editableNode().performKeyInput { pressKey(Key.Escape) }
        composeRule.waitForIdle()

        assertEquals("", fieldState?.text.toString())
        assertEquals(0, closeCount)

        editableNode().performKeyInput { pressKey(Key.Escape) }
        composeRule.waitForIdle()

        assertEquals(1, closeCount)
    }

    @Test
    fun keyboardActionPressesEnter() {
        show("maps")

        editableNode().performImeAction()

        assertEquals(1, enterCount)
    }

    @Test
    fun focusRequesterFromTheCallerFocusesTheField() {
        val focusRequester = FocusRequester()
        show(focusRequester = focusRequester)

        editableNode().assertIsFocused()
    }

    @Test
    fun containerIsASingleLineSearchBarAtLeastTouchTargetHigh() {
        show("maps")

        editableNode().assertMinTouchTargetHeight()
        val height = editableNode().getUnclippedBoundsInRoot().let { it.bottom - it.top }
        assertTrue("field height $height is not a single line bar", height < 72.dp)
        composeRule.onNodeWithText("maps").assertIsDisplayed()
    }
}
