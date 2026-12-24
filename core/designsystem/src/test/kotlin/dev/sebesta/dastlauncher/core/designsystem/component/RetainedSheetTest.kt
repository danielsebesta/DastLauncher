package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalMaterial3Api::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w360dp-h720dp-xhdpi")
class RetainedSheetTest {
    @get:Rule
    val compose = createComposeRule()

    private var item by mutableStateOf<String?>(null)
    private var picked = 0

    @Test
    fun `a sheet whose owner is done slides away before it is gone and takes no second tap`() {
        show()
        item = "Resize"
        compose.waitForIdle()
        val open = top()

        compose.mainClock.autoAdvance = false
        compose.onNodeWithText("Resize").performClick()
        Snapshot.sendApplyNotifications()
        repeat(8) { compose.mainClock.advanceTimeByFrame() }
        assertEquals(null, item)
        assertTrue("the sheet is on its way down", top() > open)

        compose.onNodeWithText("Resize").performClick()
        assertEquals(1, picked)

        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        compose.onNodeWithText("Resize").assertDoesNotExist()
    }

    @Test
    fun `a sheet opened again on its way down comes back`() {
        show()
        item = "Resize"
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        item = null
        Snapshot.sendApplyNotifications()
        repeat(4) { compose.mainClock.advanceTimeByFrame() }

        item = "Remove"
        Snapshot.sendApplyNotifications()
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()

        compose.onNodeWithText("Remove").assertIsDisplayed()
    }

    private fun show() = compose.setContent {
        DastLauncherTheme {
            RetainedSheet(item) { shown ->
                DastBottomSheet(
                    onDismissRequest = { item = null },
                    sheetState = rememberBottomSheetState(
                        initialValue = SheetValue.Hidden,
                        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
                    ),
                ) {
                    TextButton(
                        onClick = {
                            picked++
                            item = null
                        },
                    ) { Text(shown) }
                }
            }
        }
    }

    private fun top(): Float = compose.onNodeWithText("Resize", useUnmergedTree = true)
        .fetchSemanticsNode().positionOnScreen.y
}
