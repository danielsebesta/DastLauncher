package dev.sebesta.dastlauncher.core.designsystem.component

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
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
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The design-system app row: its accessible name and states, and the additive params home asked for. */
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
        // The name is the row's description, not a drawn text.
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
        // 64 dp at xhdpi is 128 px.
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
        // Start inset 40 + icon 24 + gap 12 + label column inset 4 = 80 dp = 160 px at xhdpi.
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
        // Near the row's end, where nothing but the container is ever drawn.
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
        // Home's arbiter claims a long-press or a row swipe by consuming the move and the up in the initial
        // pass, so the row's click never sees the up. The plate must still clear, not stay lit in the list
        // after the menu closes (maintainer, 2026-12-17).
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

    private companion object {
        /** A wallpaper flat enough that any plate over it is unmistakable. */
        val WALLPAPER = Color(0xFF3FA34D)
    }
}
