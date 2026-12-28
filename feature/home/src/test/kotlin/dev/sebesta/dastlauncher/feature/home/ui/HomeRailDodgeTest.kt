package dev.sebesta.dastlauncher.feature.home.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.feature.home.HomeScreen
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xxhdpi")
class HomeRailDodgeTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private fun show(thumbSide: ThumbSide, reducedMotion: Boolean = false) {
        compose.setContent {
            DastLauncherTheme(reducedMotion = reducedMotion) {
                HomeScreen(
                    state = HomeUiState.Ready(
                        favouriteItems = PreviewData.favouriteItems,
                        sections = PreviewData.homeSections,
                        preferences = HomePreferences(thumbSide = thumbSide, showAlphabetOnHome = true),
                    ),
                    onEvent = {},
                )
            }
        }
        compose.waitForIdle()
    }

    private fun stripBounds(): Rect = compose
        .onNodeWithContentDescription(compose.activity.getString(R.string.home_rail_name))
        .fetchSemanticsNode().boundsInRoot

    private fun bubbleBounds(): Rect = compose
        .onNodeWithTag(HomeTestTags.RAIL_BUBBLE, useUnmergedTree = true)
        .fetchSemanticsNode().boundsInRoot

    private fun assertBubbleInsideWindow(bubble: Rect) {
        val window = compose.onRoot().fetchSemanticsNode().boundsInRoot
        assertTrue("bubble left ${bubble.left} under window left ${window.left}", bubble.left >= window.left)
        assertTrue("bubble right ${bubble.right} over window right ${window.right}", bubble.right <= window.right)
        assertTrue("bubble top ${bubble.top} over window top ${window.top}", bubble.top >= window.top)
        assertTrue("bubble bottom ${bubble.bottom} over window bottom ${window.bottom}", bubble.bottom <= window.bottom)
    }

    private fun assertDodgesOnlyFarPastTheLetters(thumbSide: ThumbSide, reducedMotion: Boolean = false) {
        show(thumbSide, reducedMotion = reducedMotion)
        val density = compose.activity.resources.displayMetrics.density
        val window = compose.onRoot().fetchSemanticsNode().boundsInRoot
        val strip = stripBounds()
        val y = strip.top + strip.height * FINGER_HEIGHT_SHARE
        fun fromFarEdge(distanceDp: Float): Offset {
            val distance = distanceDp * density
            return Offset(if (thumbSide == ThumbSide.Right) window.left + distance else window.right - distance, y)
        }
        fun edgeDistance(bubble: Rect): Float = if (thumbSide == ThumbSide.Right) {
            window.right - bubble.center.x
        } else {
            bubble.center.x - window.left
        }
        val fingerAt = { distanceDp: Float -> window.width - distanceDp * density }
        fun assertAhead(distanceDp: Float) {
            val bubble = moveAndMeasureBubble(fromFarEdge(distanceDp))
            assertTrue("the bubble $bubble left its place at $distanceDp", edgeDistance(bubble) > fingerAt(distanceDp))
        }
        fun assertDodged(distanceDp: Float) {
            val bubble = moveAndMeasureBubble(fromFarEdge(distanceDp))
            assertTrue("the bubble $bubble did not dodge at $distanceDp", edgeDistance(bubble) < fingerAt(distanceDp))
        }
        val start = touchAndMeasureBubble(Offset(strip.center.x, y))

        listOf(300f, 200f, 100f, STILL_AHEAD_DP).forEach(::assertAhead)
        listOf(DODGED_DP, 40f, 0.5f, HELD_DP).forEach(::assertDodged)
        assertAhead(RETURNED_DP)
        assertDodged(DODGED_DP)

        compose.onRoot().performTouchInput { up() }
        compose.waitForIdle()
        val repeated = touchAndMeasureBubble(Offset(strip.center.x, y))
        assertEquals("a new touch starts ahead of the finger", start.center.x, repeated.center.x, 1f)
        compose.onRoot().performTouchInput { up() }
    }

    private fun touchAndMeasureBubble(point: Offset): Rect {
        compose.onRoot().performTouchInput { down(point) }
        compose.waitForIdle()
        return bubbleBounds().also(::assertBubbleInsideWindow)
    }

    private fun moveAndMeasureBubble(point: Offset): Rect {
        compose.onRoot().performTouchInput { moveTo(point) }
        compose.waitForIdle()
        return bubbleBounds().also(::assertBubbleInsideWindow)
    }

    @Test
    fun theBubbleDodgesOnlyFarPastTheLettersForTheRightHand() = assertDodgesOnlyFarPastTheLetters(ThumbSide.Right)

    @Test
    fun theBubbleDodgesOnlyFarPastTheLettersForTheLeftHand() = assertDodgesOnlyFarPastTheLetters(ThumbSide.Left)

    @Test
    fun withReducedMotionTheDodgeIsImmediate() = assertDodgesOnlyFarPastTheLetters(
        ThumbSide.Right,
        reducedMotion = true,
    )

    @Test
    fun swipingOutsideTheRailNeverShowsTheBubble() {
        show(ThumbSide.Right)
        val row = compose
            .onNodeWithTag(HomeTestTags.appRow(rowId(PreviewData.favourites.first().id)))
            .fetchSemanticsNode().boundsInRoot
        val window = compose.onRoot().fetchSemanticsNode().boundsInRoot
        compose.onRoot().performTouchInput {
            down(Offset(row.center.x, row.center.y))
            moveTo(Offset(window.left + 20f, row.center.y))
        }
        compose.waitForIdle()

        assertTrue(
            compose.onAllNodesWithTag(HomeTestTags.RAIL_BUBBLE, useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
        )
        compose.onRoot().performTouchInput { up() }
    }

    private companion object {
        const val FINGER_HEIGHT_SHARE = 0.4f
        const val STILL_AHEAD_DP = 60f
        const val DODGED_DP = 45f
        const val HELD_DP = 80f
        const val RETURNED_DP = 100f
    }
}
