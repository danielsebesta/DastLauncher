package dev.sebesta.dastlauncher.feature.widgets

import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.data.widgets.WidgetHeightBounds
import dev.sebesta.dastlauncher.feature.widgets.ui.BOTTOM_HANDLE_TAG
import dev.sebesta.dastlauncher.feature.widgets.ui.TOP_HANDLE_TAG
import dev.sebesta.dastlauncher.feature.widgets.ui.WidgetOptionsContent
import dev.sebesta.dastlauncher.feature.widgets.ui.WidgetResizeFrame
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w360dp-h720dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class WidgetOptionsUiTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun `options offer settings, full width, move, resize, reconfigure, add another, replace and remove`() {
        val events = mutableListOf<WidgetsEvent>()
        compose.setContent {
            DastLauncherTheme {
                WidgetOptionsContent(
                    state = WidgetOptionsState(
                        uuid = "w1",
                        label = "Weather",
                        canResize = true,
                        canReconfigure = true,
                        canOpenSettings = true,
                        fullWidth = false,
                        canMoveUp = true,
                        canMoveDown = true,
                    ),
                    onEvent = { events += it },
                )
            }
        }

        compose.onNodeWithText("Widget settings").assertIsDisplayed().performClick()
        compose.onNodeWithText("Replace clock").assertIsDisplayed().performClick()
        compose.onNodeWithText("Fill screen").assertIsDisplayed().assertIsOff().performClick()
        compose.onNodeWithText("Full width").assertIsDisplayed().assertIsOff().performClick()
        compose.onNodeWithText("Move").assertIsDisplayed()
        compose.onNodeWithContentDescription("Move up").assertIsEnabled().performClick()
        compose.onNodeWithContentDescription("Move down").assertIsEnabled().performClick()
        compose.onNodeWithText("Resize").assertIsDisplayed().performClick()
        compose.onNodeWithText("Configure").assertIsDisplayed().performClick()
        compose.onNodeWithText("Add another widget").assertIsDisplayed().performClick()
        compose.onNodeWithText("Replace widget").assertIsDisplayed().performClick()
        compose.onNodeWithText("Remove").assertIsDisplayed().performClick()

        assertEquals(
            listOf(
                WidgetsEvent.SettingsRequested,
                WidgetsEvent.ReplacesClockChanged(true),
                WidgetsEvent.FillsScreenChanged(true),
                WidgetsEvent.FullWidthChanged(true),
                WidgetsEvent.MoveUpRequested,
                WidgetsEvent.MoveDownRequested,
                WidgetsEvent.ResizeRequested,
                WidgetsEvent.ReconfigureRequested,
                WidgetsEvent.AddAnotherRequested,
                WidgetsEvent.ReplaceRequested,
                WidgetsEvent.RemoveRequested,
            ),
            events,
        )
    }

    @Test
    fun `options hide settings, reconfigure and move when unsupported or single`() {
        compose.setContent {
            DastLauncherTheme {
                WidgetOptionsContent(
                    state = WidgetOptionsState(
                        uuid = "w1",
                        label = "Clock",
                        canResize = false,
                        canReconfigure = false,
                        canOpenSettings = false,
                        fullWidth = true,
                        fillsScreen = true,
                        canMoveUp = false,
                        canMoveDown = false,
                    ),
                    onEvent = {},
                )
            }
        }

        compose.onNodeWithText("Fixed height").assertIsDisplayed()
        compose.onNodeWithText("Replace clock").assertIsDisplayed()
        compose.onNodeWithText("Fill screen").assertIsDisplayed().assertIsOn()
        compose.onNodeWithText("Full width").assertIsDisplayed().assertIsOn()
        compose.onNodeWithText("Widget settings").assertDoesNotExist()
        compose.onNodeWithText("Move").assertDoesNotExist()
        compose.onNodeWithText("Resize").assertDoesNotExist()
        compose.onNodeWithText("Configure").assertDoesNotExist()
        compose.onNodeWithText("Add another widget").assertIsDisplayed()
        compose.onNodeWithText("Replace widget").assertIsDisplayed()
        compose.onNodeWithText("Remove").assertIsDisplayed()
    }

    @Test
    fun `move disables up at top and down at bottom`() {
        compose.setContent {
            DastLauncherTheme {
                WidgetOptionsContent(
                    state = WidgetOptionsState(
                        uuid = "w1",
                        label = "Weather",
                        canMoveUp = false,
                        canMoveDown = true,
                    ),
                    onEvent = {},
                )
            }
        }

        compose.onNodeWithContentDescription("Move up").assertIsNotEnabled()
        compose.onNodeWithContentDescription("Move down").assertIsEnabled()
    }

    private fun setResizeFrame(
        currentDp: Int = CURRENT_DP,
        heights: MutableList<Int>,
        onDone: () -> Unit = {},
    ) {
        compose.setContent {
            DastLauncherTheme {
                WidgetResizeFrame(
                    currentHeightDp = currentDp,
                    bounds = WidgetHeightBounds(minDp = MIN_DP, maxDp = MAX_DP),
                    onHeightChange = { heights += it },
                    onDone = onDone,
                ) { heightDp ->
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(heightDp.dp)
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                    )
                }
            }
        }
    }

    private fun dragBottomEdge(dy: Float) {
        compose.onNodeWithTag(BOTTOM_HANDLE_TAG).performTouchInput {
            down(center)
            moveBy(Offset(0f, dy))
            up()
        }
        Snapshot.sendApplyNotifications()
    }

    private fun resizeActions() = compose
        .onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.CustomActions))
        .onFirst()
        .fetchSemanticsNode()
        .config[SemanticsActions.CustomActions]

    @Test
    fun `dragging the bottom edge resizes with no steppers, number or done button and saves itself when idle`() {
        val heights = mutableListOf<Int>()
        var done = false
        setResizeFrame(heights = heights, onDone = { done = true })
        compose.mainClock.autoAdvance = false
        compose.mainClock.advanceTimeBy(FIRST_FRAMES_MS)

        val dragPx = with(compose.density) { STEP_DP.dp.toPx() }
        dragBottomEdge(dragPx)
        compose.mainClock.advanceTimeBy(HALF_A_SECOND_MS)
        assertEquals(emptyList<Int>(), heights)
        assertEquals(false, done)

        compose.mainClock.advanceTimeBy(ONE_SECOND_MS + HALF_A_SECOND_MS)
        assertEquals(listOf(DRAGGED_DP), heights)
        assertEquals(true, done)
    }

    @Test
    fun `the bottom edge follows the finger one to one while the grip moves with it`() {
        val heights = mutableListOf<Int>()
        setResizeFrame(heights = heights)
        compose.mainClock.autoAdvance = false
        compose.mainClock.advanceTimeBy(FIRST_FRAMES_MS)

        val stepPx = with(compose.density) { STEP_DP.dp.toPx() } / STEPS_PER_DRAG
        compose.onNodeWithTag(BOTTOM_HANDLE_TAG).performTouchInput { down(center) }
        repeat(STEPS_PER_DRAG * 2) {
            compose.onNodeWithTag(BOTTOM_HANDLE_TAG).performTouchInput { moveBy(Offset(0f, stepPx)) }
            Snapshot.sendApplyNotifications()
            compose.mainClock.advanceTimeByFrame()
        }
        compose.onNodeWithTag(BOTTOM_HANDLE_TAG).performTouchInput { up() }
        Snapshot.sendApplyNotifications()
        compose.mainClock.advanceTimeBy(ONE_SECOND_MS + HALF_A_SECOND_MS)

        assertEquals(listOf(TWICE_DRAGGED_DP), heights)
    }

    private fun showResizeFrameAboveARow() {
        compose.setContent {
            DastLauncherTheme {
                Column {
                    Spacer(Modifier.height(200.dp))
                    WidgetResizeFrame(
                        currentHeightDp = CURRENT_DP,
                        bounds = WidgetHeightBounds(minDp = MIN_DP, maxDp = MAX_DP),
                        onHeightChange = {},
                        onDone = {},
                    ) { heightDp -> Box(Modifier.fillMaxWidth().height(heightDp.dp).testTag("widget")) }
                    Box(Modifier.fillMaxWidth().height(48.dp).testTag("below"))
                }
            }
        }
        compose.mainClock.autoAdvance = false
        compose.mainClock.advanceTimeBy(FIRST_FRAMES_MS)
    }

    private fun bounds(tag: String) = compose.onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot

    @Test
    fun `the top edge follows the finger while the bottom edge and the row below stay`() {
        showResizeFrameAboveARow()
        val widget = bounds("widget")
        val below = bounds("below")
        val stepPx = with(compose.density) { STEP_DP.dp.toPx() }

        compose.onNodeWithTag(TOP_HANDLE_TAG).performTouchInput {
            down(center)
            moveBy(Offset(0f, -stepPx))
        }
        Snapshot.sendApplyNotifications()
        compose.mainClock.advanceTimeByFrame()
        assertEquals(widget.top - stepPx, bounds("widget").top, 1f)
        assertEquals(widget.bottom, bounds("widget").bottom, 1f)
        assertEquals(below, bounds("below"))

        compose.onNodeWithTag(TOP_HANDLE_TAG).performTouchInput { up() }
        Snapshot.sendApplyNotifications()
        compose.mainClock.advanceTimeBy(ONE_SECOND_MS)
        assertEquals(widget.top, bounds("widget").top, 1f)
        val grownPx = with(compose.density) { (DRAGGED_DP - CURRENT_DP).dp.toPx() }
        assertEquals(widget.height + grownPx, bounds("widget").height, 1f)
        assertEquals(below.top + grownPx, bounds("below").top, 1f)
    }

    @Test
    fun `an edge touched again before the widget settles does not jump`() {
        showResizeFrameAboveARow()
        val stepPx = with(compose.density) { STEP_DP.dp.toPx() }
        listOf(TOP_HANDLE_TAG, BOTTOM_HANDLE_TAG).forEach { next ->
            compose.onNodeWithTag(TOP_HANDLE_TAG).performTouchInput {
                down(center)
                moveBy(Offset(0f, -stepPx))
                up()
            }
            Snapshot.sendApplyNotifications()
            repeat(2) { compose.mainClock.advanceTimeByFrame() }
            val widget = bounds("widget")
            val below = bounds("below")

            compose.onNodeWithTag(next).performTouchInput { down(center) }
            Snapshot.sendApplyNotifications()
            compose.mainClock.advanceTimeByFrame()
            assertEquals(widget.top, bounds("widget").top, SETTLING_FRAME_PX)
            assertEquals(below.top, bounds("below").top, SETTLING_FRAME_PX)

            compose.onNodeWithTag(next).performTouchInput { up() }
            Snapshot.sendApplyNotifications()
            compose.mainClock.advanceTimeBy(HALF_A_SECOND_MS)
        }
    }

    @Test
    fun `the outline has no steppers, no height number and no done button`() {
        setResizeFrame(heights = mutableListOf())

        compose.onNodeWithText("Done").assertDoesNotExist()
        compose.onNodeWithText("120 dp").assertDoesNotExist()
        compose.onNodeWithText("+").assertDoesNotExist()
        compose.onNodeWithText("-").assertDoesNotExist()
    }

    @Test
    fun `touching an edge again keeps the outline open and only the last height is saved`() {
        val heights = mutableListOf<Int>()
        var done = false
        setResizeFrame(heights = heights, onDone = { done = true })
        compose.mainClock.autoAdvance = false
        compose.mainClock.advanceTimeBy(FIRST_FRAMES_MS)
        val dragPx = with(compose.density) { STEP_DP.dp.toPx() }

        repeat(2) {
            dragBottomEdge(dragPx)
            compose.mainClock.advanceTimeBy(HALF_A_SECOND_MS)
        }
        assertEquals(false, done)

        compose.mainClock.advanceTimeBy(ONE_SECOND_MS)
        assertEquals(listOf(TWICE_DRAGGED_DP), heights)
        assertEquals(true, done)
    }

    @Test
    fun `an outline nobody touches closes without saving anything`() {
        val heights = mutableListOf<Int>()
        var done = false
        setResizeFrame(heights = heights, onDone = { done = true })
        compose.mainClock.autoAdvance = false
        compose.mainClock.advanceTimeBy(FIRST_FRAMES_MS)

        compose.mainClock.advanceTimeBy(ONE_SECOND_MS)
        assertEquals(false, done)
        compose.mainClock.advanceTimeBy(UNTOUCHED_WAIT_MS)
        assertEquals(true, done)
        assertEquals(emptyList<Int>(), heights)
    }

    @Test
    fun `the accessibility actions step the height and save at once`() {
        val heights = mutableListOf<Int>()
        setResizeFrame(heights = heights)

        val actions = resizeActions()
        actions.first { it.label == "Increase height" }.action()
        actions.first { it.label == "Decrease height" }.action()

        assertEquals(listOf(CURRENT_DP + STEP_DP, CURRENT_DP), heights)
    }

    @Test
    fun `the decrease action does nothing at the minimum height`() {
        val heights = mutableListOf<Int>()
        setResizeFrame(currentDp = MIN_DP, heights = heights)

        val actions = resizeActions()

        assertEquals(false, actions.first { it.label == "Decrease height" }.action())
        assertEquals(emptyList<Int>(), heights)
    }

    private companion object {
        const val MIN_DP = 64
        const val MAX_DP = 200
        const val CURRENT_DP = 120
        const val STEP_DP = 16
        const val SETTLING_FRAME_PX = 12f

        const val DRAGGED_DP = 144
        const val TWICE_DRAGGED_DP = 160
        const val FIRST_FRAMES_MS = 100L
        const val STEPS_PER_DRAG = 4
        const val HALF_A_SECOND_MS = 500L
        const val ONE_SECOND_MS = 1000L
        const val UNTOUCHED_WAIT_MS = 8000L
    }
}
