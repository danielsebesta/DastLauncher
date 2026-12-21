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
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.abs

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

    private fun assertDodgesTowardsThumb(thumbSide: ThumbSide, reducedMotion: Boolean = false) {
        show(thumbSide, reducedMotion = reducedMotion)
        val density = compose.activity.resources.displayMetrics.density
        val window = compose.onRoot().fetchSemanticsNode().boundsInRoot
        val strip = stripBounds()
        val start = Offset(strip.center.x, strip.top + strip.height * FINGER_HEIGHT_SHARE)
        val normal = touchAndMeasureBubble(start)
        val pulled = moveAndMeasureBubble(Offset(window.center.x, start.y))
        assertStaysOnDefaultSide(thumbSide, normal, pulled)

        val farX = if (thumbSide == ThumbSide.Right) window.left + 20f else window.right - 20f
        val dodged = moveAndMeasureBubble(Offset(farX, start.y))
        val movedPx = 40f * density
        assertDodgedOpposite(thumbSide, pulled, dodged, movedPx)

        val hysteresisX = if (thumbSide == ThumbSide.Right) {
            window.right - HYSTERESIS_EDGE_DP * density
        } else {
            window.left + HYSTERESIS_EDGE_DP * density
        }
        val held = moveAndMeasureBubble(Offset(hysteresisX, start.y))
        assertTrue(
            "bubble should stay dodged inside the hysteresis band: dodged $dodged held $held",
            abs(held.center.x - dodged.center.x) < movedPx,
        )

        compose.onRoot().performTouchInput { up() }
        compose.waitForIdle()
        val repeated = touchAndMeasureBubble(start)
        assertTrue(
            "a new touch starts from the default side: $normal vs $repeated",
            abs(repeated.center.x - normal.center.x) < movedPx,
        )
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

    private fun assertStaysOnDefaultSide(thumbSide: ThumbSide, normal: Rect, pulled: Rect) {
        if (thumbSide == ThumbSide.Right) {
            assertTrue(
                "pulling halfway keeps the bubble left of rest: $normal vs $pulled",
                pulled.center.x < normal.center.x,
            )
        } else {
            assertTrue(
                "pulling halfway keeps the bubble right of rest: $normal vs $pulled",
                pulled.center.x > normal.center.x,
            )
        }
    }

    private fun assertDodgedOpposite(thumbSide: ThumbSide, pulled: Rect, dodged: Rect, movedPx: Float) {
        if (thumbSide == ThumbSide.Right) {
            assertTrue(
                "bubble should dodge right of pulled position: pulled $pulled dodged $dodged",
                dodged.center.x >= pulled.center.x + movedPx,
            )
        } else {
            assertTrue(
                "bubble should dodge left of pulled position: pulled $pulled dodged $dodged",
                dodged.center.x <= pulled.center.x - movedPx,
            )
        }
    }

    @Test
    fun draggingFarInwardDodgesTheBubbleToTheRightForTheRightHand() {
        assertDodgesTowardsThumb(ThumbSide.Right)
    }

    @Test
    fun draggingFarInwardDodgesTheBubbleToTheLeftForTheLeftHand() {
        assertDodgesTowardsThumb(ThumbSide.Left)
    }

    @Test
    fun reducedMotionSnapsTheDodgedBubbleImmediately() {
        assertDodgesTowardsThumb(ThumbSide.Right, reducedMotion = true)
    }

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
        const val HYSTERESIS_EDGE_DP = 296f
    }
}
