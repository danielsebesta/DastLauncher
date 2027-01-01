package dev.sebesta.dastlauncher.feature.widgets

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.data.widgets.WidgetHeightBounds
import dev.sebesta.dastlauncher.feature.widgets.ui.ResizeGrip
import dev.sebesta.dastlauncher.feature.widgets.ui.WidgetResizeFrame
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w360dp-h720dp-xhdpi")
class WidgetResizeFrameTest {
    @get:Rule
    val compose = createComposeRule()

    private var resizing by mutableStateOf(false)
    private var savedDp by mutableIntStateOf(CURRENT_DP)
    private val heights = mutableListOf<Int>()
    private var storesHeights = true
    private var shown by mutableStateOf(true)
    private var attached = 0

    @Before
    fun show() {
        compose.setContent {
            DastLauncherTheme {
                Column {
                    Spacer(Modifier.height(200.dp))
                    if (shown) {
                        WidgetResizeFrame(
                            resizing = resizing,
                            heightDp = savedDp,
                            bounds = WidgetHeightBounds(minDp = MIN_DP, maxDp = MAX_DP),
                            onHeightChange = {
                                heights += it
                                if (storesHeights) savedDp = it
                            },
                            onDone = { resizing = false },
                            endsWhenGone = true,
                        ) {
                            DisposableEffect(Unit) {
                                attached++
                                onDispose {}
                            }
                            Box(Modifier.fillMaxWidth().height(savedDp.dp).testTag("widget"))
                        }
                    }
                    Box(Modifier.fillMaxWidth().height(48.dp).testTag("below"))
                }
            }
        }
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
    }

    @Test
    fun `starting and ending moves nothing and keeps the widget`() {
        val widget = bounds("widget")
        val below = bounds("below")

        start()
        assertEquals(widget, bounds("widget"))
        assertEquals(below, bounds("below"))

        pass(UNTOUCHED_WAIT_MS + SETTLE_MS)
        assertEquals(false, resizing)
        assertEquals(widget, bounds("widget"))
        assertEquals(below, bounds("below"))
        assertEquals(emptyList<Int>(), heights)
        assertEquals(1, attached)
    }

    @Test
    fun `the bottom edge follows the finger to the pixel`() {
        start()
        val widget = bounds("widget")
        press(ResizeGrip.Bottom)

        repeat(9) { step ->
            pull(ResizeGrip.Bottom, 3f)
            assertEquals(widget.top, bounds("widget").top, 0f)
            assertEquals(widget.bottom + 3f * (step + 1), bounds("widget").bottom, 1f)
            assertEquals(bounds("widget").bottom, bounds("below").top, 1f)
        }
    }

    @Test
    fun `the top edge follows the finger while the bottom edge and the row below stay`() {
        start()
        val widget = bounds("widget")
        val below = bounds("below")
        press(ResizeGrip.Top)

        repeat(5) { pull(ResizeGrip.Top, -7f) }
        assertEquals(widget.top - 35f, bounds("widget").top, 1f)
        assertEquals(widget.bottom, bounds("widget").bottom, 1f)
        assertEquals(below, bounds("below"))

        lift(ResizeGrip.Top)
        pass(SETTLE_MS)
        assertEquals(widget.top, bounds("widget").top, 1f)
        assertEquals(px(LARGER_DP), bounds("widget").height, 1f)
        assertEquals(widget.top + px(LARGER_DP), bounds("below").top, 1f)
    }

    @Test
    fun `after the finger lifts the height glides to the grid`() {
        start()
        press(ResizeGrip.Bottom)
        pull(ResizeGrip.Bottom, 41f)
        val released = bounds("widget").height

        lift(ResizeGrip.Bottom)
        val steps = (0..30).map {
            compose.mainClock.advanceTimeByFrame()
            bounds("widget").height
        }

        assertTrue(kotlin.math.abs(steps.first() - released) <= 3f)
        (listOf(released) + steps).zipWithNext { before, after -> assertTrue(kotlin.math.abs(after - before) <= 4f) }
        assertEquals(px(LARGER_DP), steps.last(), 1f)
    }

    @Test
    fun `an edge caught again before it settles does not jump`() {
        start()
        listOf(ResizeGrip.Top, ResizeGrip.Bottom).forEach { next ->
            press(ResizeGrip.Top)
            pull(ResizeGrip.Top, -40f)
            lift(ResizeGrip.Top)
            repeat(3) { compose.mainClock.advanceTimeByFrame() }
            val widget = bounds("widget")

            press(next)
            assertEquals(widget.top, bounds("widget").top, NEXT_FRAME_PX)
            assertEquals(widget.bottom, bounds("widget").bottom, NEXT_FRAME_PX)
            lift(next)
            pass(HALF_A_SECOND_MS)
        }
    }

    @Test
    fun `the height stays while it is being saved`() {
        storesHeights = false
        start()
        press(ResizeGrip.Bottom)
        pull(ResizeGrip.Bottom, 32f)
        lift(ResizeGrip.Bottom)
        pass(IDLE_MS + 100)

        assertEquals(listOf(LARGER_DP), heights)
        assertEquals(false, resizing)
        assertEquals(px(LARGER_DP), bounds("widget").height, 1f)

        savedDp = LARGER_DP
        Snapshot.sendApplyNotifications()
        pass(HALF_A_SECOND_MS)
        assertEquals(px(LARGER_DP), bounds("widget").height, 1f)
    }

    @Test
    fun `touching an edge again keeps it open and only the last height is saved`() {
        start()
        repeat(2) {
            press(ResizeGrip.Bottom)
            pull(ResizeGrip.Bottom, 32f)
            lift(ResizeGrip.Bottom)
            pass(HALF_A_SECOND_MS)
        }
        assertEquals(true, resizing)

        pass(IDLE_MS)
        assertEquals(listOf(LARGEST_STEP_DP), heights)
        assertEquals(false, resizing)
    }

    @Test
    fun `resizing again waits for the first touch as long as the first time`() {
        start()
        press(ResizeGrip.Bottom)
        pull(ResizeGrip.Bottom, 32f)
        lift(ResizeGrip.Bottom)
        pass(IDLE_MS + HALF_A_SECOND_MS)
        assertEquals(false, resizing)

        start()
        pass(IDLE_MS * 3)
        assertEquals(true, resizing)
    }

    @Test
    fun `closing the card while resizing saves the height and ends resizing`() {
        start()
        press(ResizeGrip.Bottom)
        pull(ResizeGrip.Bottom, 32f)
        lift(ResizeGrip.Bottom)

        shown = false
        Snapshot.sendApplyNotifications()
        pass(FIRST_FRAMES_MS)

        assertEquals(listOf(LARGER_DP), heights)
        assertEquals(false, resizing)
    }

    @Test
    fun `the edges stop at the limits`() {
        start()
        press(ResizeGrip.Bottom)
        pull(ResizeGrip.Bottom, 2_000f)
        assertEquals(px(MAX_DP), bounds("widget").height, 1f)
        pull(ResizeGrip.Bottom, -3_000f)
        assertEquals(px(MIN_DP), bounds("widget").height, 1f)
    }

    @Test
    fun `the accessibility actions step the height and save at once`() {
        start()
        assertTrue(action("Increase height"))
        Snapshot.sendApplyNotifications()
        pass(100)
        assertTrue(action("Decrease height"))

        assertEquals(listOf(CURRENT_DP + 16, CURRENT_DP), heights)
    }

    private fun start() {
        resizing = true
        Snapshot.sendApplyNotifications()
        pass(FIRST_FRAMES_MS)
    }

    private fun press(grip: ResizeGrip) = touch(grip) { down(center) }

    private fun pull(grip: ResizeGrip, dy: Float) = touch(grip) { moveBy(Offset(0f, dy)) }

    private fun lift(grip: ResizeGrip) = touch(grip) { up() }

    private fun touch(grip: ResizeGrip, input: androidx.compose.ui.test.TouchInjectionScope.() -> Unit) {
        compose.onNodeWithTag(grip.tag).performTouchInput(input)
        Snapshot.sendApplyNotifications()
        compose.mainClock.advanceTimeByFrame()
    }

    private fun pass(millis: Long) = compose.mainClock.advanceTimeBy(millis)

    private fun px(dp: Int): Float = with(compose.density) { dp.dp.toPx() }

    private fun bounds(tag: String) = compose.onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot

    private fun action(label: String): Boolean = compose
        .onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.CustomActions))
        .onFirst()
        .fetchSemanticsNode()
        .config[SemanticsActions.CustomActions]
        .first { it.label == label }
        .action()

    private companion object {
        const val MIN_DP = 64
        const val MAX_DP = 200
        const val CURRENT_DP = 128
        const val LARGER_DP = 144
        const val LARGEST_STEP_DP = 160
        const val NEXT_FRAME_PX = 8f
        const val FIRST_FRAMES_MS = 100L
        const val HALF_A_SECOND_MS = 500L
        const val IDLE_MS = 1_000L
        const val SETTLE_MS = 900L
        const val UNTOUCHED_WAIT_MS = 8_000L
    }
}
