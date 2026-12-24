package dev.sebesta.dastlauncher.core.designsystem.component

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.R
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xhdpi")
class AppRowTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun tapCarriesItsLabelAndStillClicks() {
        var clicks = 0
        composeRule.setContent {
            DastLauncherTheme {
                AppRow(
                    label = "Phone",
                    onClick = { clicks++ },
                    icon = { Box(Modifier.size(Sizes.RowIcon)) },
                    profileLabel = "Work",
                    statusTags = listOf("Paused"),
                    onClickLabel = "Open Phone",
                )
            }
        }

        composeRule.onNodeWithText("Phone").performClick()
        assertEquals(1, clicks)
        val row = composeRule.onNodeWithText("Phone", useUnmergedTree = false).fetchSemanticsNode()
        assertEquals("Open Phone", row.config[SemanticsActions.OnClick].label)
        assertEquals("Work, Paused", row.config[SemanticsProperties.StateDescription])
    }

    @Test
    fun iconOnlyRowKeepsItsLabelAsTheAccessibleName() {
        var clicks = 0
        composeRule.setContent {
            DastLauncherTheme {
                AppRow(
                    label = "Phone",
                    onClick = { clicks++ },
                    icon = { Box(Modifier.size(Sizes.RowIcon)) },
                    showLabel = false,
                )
            }
        }

        composeRule.onNodeWithContentDescription("Phone").performClick()
        assertEquals(1, clicks)
        composeRule.onAllNodesWithText("Phone", useUnmergedTree = true).assertCountEquals(0)
    }

    @Test
    fun overCapCountIsReadAndShownAsOverTheCap() {
        composeRule.setContent {
            DastLauncherTheme {
                AppRow(
                    label = "Phone",
                    onClick = {},
                    icon = { Box(Modifier.size(Sizes.RowIcon)) },
                    notificationCount = 99,
                    notificationCountExceedsCap = true,
                )
            }
        }

        val description =
            context.resources.getQuantityString(R.plurals.designsystem_notification_count_over_cap, 99, "99")
        composeRule.onNodeWithContentDescription(description).assertExists()
        composeRule.onNodeWithText("99+", useUnmergedTree = true).assertExists()
    }

    @Test
    fun theRequestedMinimumHeightIsTheRowHeight() {
        composeRule.setContent {
            DastLauncherTheme {
                AppRow(
                    label = "Phone",
                    onClick = {},
                    icon = { Box(Modifier.size(Sizes.RowIcon)) },
                    minHeight = 64.dp,
                )
            }
        }

        val height = composeRule.onNodeWithText("Phone", useUnmergedTree = false)
            .fetchSemanticsNode()
            .boundsInRoot
            .height
        assertEquals(128f, height, 2f)
    }

    @Test
    fun contentPaddingInsetsTheLabelFromTheRowEdge() {
        composeRule.setContent {
            DastLauncherTheme {
                AppRow(
                    label = "Phone",
                    onClick = {},
                    icon = { Box(Modifier.size(Sizes.RowIcon)) },
                    contentPadding = PaddingValues(start = 40.dp),
                )
            }
        }

        val left = composeRule.onNodeWithText("Phone", useUnmergedTree = true)
            .fetchSemanticsNode()
            .boundsInRoot
            .left
        assertEquals(160f, left, 2f)
    }

    @Test
    fun theOnWallpaperContainerIsAbsentAtRestAndUpWhileTheRowIsPressed() {
        composeRule.setContent {
            DastLauncherTheme {
                Box(Modifier.fillMaxSize().background(WALLPAPER)) {
                    AppRow(label = "Phone", onClick = {}, icon = { Box(Modifier.size(Sizes.RowIcon)) })
                }
            }
        }
        val row = composeRule.onNodeWithText("Phone").fetchSemanticsNode().boundsInRoot
        val x = (row.right - 8f).toInt()
        val y = row.center.y.toInt()

        val atRest = composeRule.onRoot().captureToImage().toPixelMap()[x, y]
        assertEquals(WALLPAPER, atRest)

        composeRule.onNodeWithText("Phone").performTouchInput { down(center) }
        composeRule.waitForIdle()
        val pressed = composeRule.onRoot().captureToImage().toPixelMap()[x, y]
        composeRule.onNodeWithText("Phone").performTouchInput { up() }

        assertNotEquals(atRest, pressed)
    }

    @Test
    fun thePlateClearsWhenAParentClaimsTheTouchAndConsumesTheUp() {
        composeRule.setContent {
            DastLauncherTheme {
                Box(
                    Modifier.fillMaxSize().background(WALLPAPER).pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                if (event.type == PointerEventType.Release) {
                                    event.changes.forEach { it.consume() }
                                }
                            }
                        }
                    },
                ) {
                    AppRow(label = "Phone", onClick = {}, icon = { Box(Modifier.size(Sizes.RowIcon)) })
                }
            }
        }
        val row = composeRule.onNodeWithText("Phone").fetchSemanticsNode().boundsInRoot
        val x = (row.right - 8f).toInt()
        val y = row.center.y.toInt()

        composeRule.onNodeWithText("Phone").performTouchInput { down(center) }
        composeRule.waitForIdle()
        val pressed = composeRule.onRoot().captureToImage().toPixelMap()[x, y]
        assertNotEquals(WALLPAPER, pressed)

        composeRule.onNodeWithText("Phone").performTouchInput { up() }
        composeRule.waitForIdle()
        val after = composeRule.onRoot().captureToImage().toPixelMap()[x, y]
        assertEquals(WALLPAPER, after)
    }

    @Test
    fun `a tap shorter than the platform press delay shows the plate and lets it go`() {
        showRowOnWallpaper()
        composeRule.mainClock.autoAdvance = false

        composeRule.onNodeWithText("Phone").performTouchInput {
            down(center)
            advanceEventTime(QUICK_TAP_MS)
            up()
        }
        composeRule.mainClock.advanceTimeBy(HALFWAY_MS)
        assertNotEquals(WALLPAPER, plateColor())

        composeRule.mainClock.advanceTimeBy(SETTLED_MS)
        assertEquals(WALLPAPER, plateColor())
    }

    @Test
    fun `the icon dips under the finger and comes back`() {
        showRowOnWallpaper()
        val rest = iconWidth()

        composeRule.onNodeWithText("Phone").performTouchInput { down(center) }
        composeRule.mainClock.advanceTimeBy(SETTLED_MS)
        assertTrue(iconWidth() < rest)

        composeRule.onNodeWithText("Phone").performTouchInput { up() }
        composeRule.mainClock.advanceTimeBy(SETTLED_MS)
        assertEquals(rest, iconWidth(), 0.5f)
    }

    @Test
    fun `the icon keeps its size with reduced motion`() {
        showRowOnWallpaper(reducedMotion = true)
        val rest = iconWidth()

        composeRule.onNodeWithText("Phone").performTouchInput { down(center) }
        composeRule.mainClock.advanceTimeBy(SETTLED_MS)

        assertEquals(rest, iconWidth(), 0.5f)
    }

    @Test
    fun `a finger that starts to scroll lights nothing`() {
        composeRule.setContent {
            DastLauncherTheme {
                LazyColumn(Modifier.fillMaxSize().background(WALLPAPER)) {
                    items(30) { index ->
                        AppRow(label = "App $index", onClick = {}, icon = { Box(Modifier.size(Sizes.RowIcon)) })
                    }
                }
            }
        }
        val row = composeRule.onNodeWithText("App 5").fetchSemanticsNode().boundsInRoot
        composeRule.mainClock.autoAdvance = false

        composeRule.onRoot().performTouchInput {
            down(row.center)
            moveBy(Offset(0f, -viewConfiguration.touchSlop * 2), delayMillis = 8)
            moveBy(Offset(0f, -viewConfiguration.touchSlop), delayMillis = 8)
        }
        composeRule.mainClock.advanceTimeBy(HALFWAY_MS)

        val pixels = composeRule.onRoot().captureToImage().toPixelMap()
        val edge = pixels.width - 8
        assertTrue((0 until pixels.height).all { y -> pixels[edge, y] == WALLPAPER })
    }

    private fun showRowOnWallpaper(reducedMotion: Boolean = false) {
        composeRule.setContent {
            DastLauncherTheme(reducedMotion = reducedMotion) {
                Box(Modifier.fillMaxSize().background(WALLPAPER)) {
                    AppRow(
                        label = "Phone",
                        onClick = {},
                        icon = { Box(Modifier.size(Sizes.RowIcon).testTag(ICON)) },
                    )
                }
            }
        }
    }

    private fun plateColor(): Color {
        val row = composeRule.onNodeWithText("Phone").fetchSemanticsNode().boundsInRoot
        val pixels = composeRule.onRoot().captureToImage().toPixelMap()
        return pixels[(row.right - 8f).toInt(), row.center.y.toInt()]
    }

    private fun iconWidth(): Float =
        composeRule.onNodeWithTag(ICON, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.width

    private companion object {
        const val ICON = "icon"
        const val QUICK_TAP_MS = 60L
        const val HALFWAY_MS = 100L
        const val SETTLED_MS = 1_000L
        val WALLPAPER = Color(0xFF3FA34D)
    }
}
