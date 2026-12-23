package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalMaterial3Api::class, ExperimentalTestApi::class, ExperimentalComposeUiApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w360dp-h720dp-xhdpi")
class DastBottomSheetTest {
    @get:Rule
    val compose = createComposeRule()

    private val closed = mutableListOf<String>()

    private fun show(withInnerPage: Boolean) {
        compose.setContent {
            DastLauncherTheme {
                var open by remember { mutableStateOf(true) }
                if (open) {
                    val state = rememberBottomSheetState(
                        initialValue = SheetValue.Hidden,
                        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
                    )
                    DastBottomSheet(
                        onDismissRequest = {
                            closed += "sheet"
                            open = false
                        },
                        sheetState = state,
                    ) {
                        var onPage by remember { mutableStateOf(withInnerPage) }
                        BackHandler(enabled = onPage) {
                            closed += "page"
                            onPage = false
                        }
                        val focus = remember { FocusRequester() }
                        Column {
                            Button(onClick = {}, modifier = Modifier.size(96.dp).focusRequester(focus)) { Text("Row") }
                        }
                        LaunchedEffect(focus) { focus.requestFocus() }
                    }
                }
            }
        }
        compose.waitForIdle()
    }

    private fun pressEscape() {
        compose.onNodeWithText("Row").performKeyInput { pressKey(Key.Escape) }
        compose.waitForIdle()
    }

    @Test
    fun escapeClosesTheSheet() {
        show(withInnerPage = false)
        pressEscape()

        assertEquals(listOf("sheet"), closed)
    }

    @Test
    fun escapeLeavesAPageInsideTheSheetFirst() {
        show(withInnerPage = true)
        pressEscape()
        assertEquals(listOf("page"), closed)

        pressEscape()
        assertEquals(listOf("page", "sheet"), closed)
    }
}
