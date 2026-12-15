package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.testing.assertHasRole
import dev.sebesta.dastlauncher.core.testing.assertMinTouchTargetHeight
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
class ConnectedButtonGroupTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun exposesSelectedSemanticsRoleAndMinimumHeight() {
        var selected by mutableStateOf("Left")
        composeRule.setContent {
            DastLauncherTheme {
                ConnectedButtonGroup(
                    options = listOf("Left", "Auto", "Right"),
                    selected = selected,
                    onSelect = { selected = it },
                    label = { it },
                )
            }
        }

        composeRule.onNodeWithText("Left")
            .assertIsSelected()
            .assertHasRole(Role.RadioButton)
            .assertMinTouchTargetHeight(Sizes.ConnectedButtonMinHeight)
        composeRule.onNodeWithText("Auto").assertIsNotSelected()
        composeRule.onNodeWithText("Right").assertIsNotSelected()

        composeRule.onNodeWithText("Right").performClick()
        assertEquals("Right", selected)
        composeRule.onNodeWithText("Right").assertIsSelected()
        composeRule.onNodeWithText("Left").assertIsNotSelected()
    }

    @Test
    fun passesActiveStateToIconSlotAndHonoursDisabledState() {
        var clicks = 0
        composeRule.setContent {
            DastLauncherTheme {
                ConnectedButtonGroup(
                    options = listOf("One", "Two"),
                    selected = "One",
                    onSelect = { clicks++ },
                    label = { it },
                    icon = { option, isSelected ->
                        Box(Modifier.testTag("icon-$option-$isSelected"))
                    },
                    enabled = false,
                )
            }
        }

        composeRule.onNodeWithTag("icon-One-true", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithTag("icon-Two-false", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithText("Two").performClick()
        assertEquals(0, clicks)
    }

    @Test
    fun stacksIconAboveLabelVerticallyWithEqualTileHeights() {
        composeRule.setContent {
            DastLauncherTheme {
                ConnectedButtonGroup(
                    options = listOf("Favourite", "Folder", "Edit", "Hide"),
                    selected = "Favourite",
                    onSelect = {},
                    label = { it },
                    modifier = Modifier.padding(horizontal = Spacing.Large),
                    icon = { option, _ ->
                        if (option == "Favourite") {
                            Box(Modifier.size(Sizes.RowIcon).testTag("fav-icon"))
                        }
                    },
                )
            }
        }

        val iconBounds = composeRule.onNodeWithTag("fav-icon", useUnmergedTree = true).getUnclippedBoundsInRoot()
        val labelNode = composeRule.onNodeWithText("Favourite")
        val favBounds = labelNode.getUnclippedBoundsInRoot()
        val folderBounds = composeRule.onNodeWithText("Folder").getUnclippedBoundsInRoot()

        assertTrue(
            "Expected icon ($iconBounds) above label inside tile",
            iconBounds.bottom <= favBounds.bottom,
        )
        val iconCenterY = (iconBounds.top + iconBounds.bottom) / 2f
        val tileCenterY = (favBounds.top + favBounds.bottom) / 2f
        assertTrue(
            "Expected icon center ($iconCenterY) above tile center ($tileCenterY)",
            iconCenterY < tileCenterY,
        )
        assertEquals(favBounds.bottom - favBounds.top, folderBounds.bottom - folderBounds.top)
    }

    @Test
    fun fourTileFavouriteFitsWithoutEllipsisAtDefaultFontScale() {
        assertFourTileFavouriteDoesNotEllipsize(fontScale = 1f)
    }

    // Allo labelLarge renders "Favourite" at ~82 dp at 1.3x; on a 360 dp sheet (80.5 dp/tile) that
    // exceeds the tile width while 411 dp phones (93.25 dp/tile) fit the full label without ellipsis.
    @Test
    @Config(qualifiers = "w411dp-h640dp-xhdpi")
    fun fourTileFavouriteFitsWithoutEllipsisAt130FontScale() {
        assertFourTileFavouriteDoesNotEllipsize(fontScale = 1.3f)
    }

    @Test
    fun fourTileGroupWrapsInsteadOfEllipsizingAt200FontScale() {
        setFourTileContent(fontScale = 2f)

        val tileHeights = listOf("Favourite", "Folder", "Edit", "Hide").map { label ->
            val node = composeRule.onNodeWithText(label).assertIsDisplayed()
            val layout = textLayoutFor(label)
            assertTrue("Expected at most 2 lines at 200% for $label", layout.lineCount <= 2)
            assertFalse("Unexpected ellipsis at 200% for $label", layout.isLineEllipsized(layout.lineCount - 1))
            val bounds = node.getUnclippedBoundsInRoot()
            bounds.bottom - bounds.top
        }
        assertTrue(tileHeights.all { it >= Sizes.ConnectedButtonMinHeight })
        assertTrue(tileHeights.distinct().size == 1)
    }

    private fun assertFourTileFavouriteDoesNotEllipsize(fontScale: Float) {
        setFourTileContent(fontScale = fontScale)

        listOf("Favourite", "Folder", "Edit", "Hide").forEach { label ->
            composeRule.onNodeWithText(label).assertIsDisplayed()
            val layout = textLayoutFor(label)
            assertEquals("Expected 1 line at ${fontScale}x for $label", 1, layout.lineCount)
            assertFalse("Unexpected ellipsis at ${fontScale}x for $label", layout.isLineEllipsized(0))
            assertFalse("Unexpected vertical overflow at ${fontScale}x for $label", layout.didOverflowHeight)
            assertTrue(
                "Expected line right (${layout.getLineRight(0)}) within paragraph width " +
                    "(${layout.multiParagraph.width}) at ${fontScale}x for $label",
                layout.getLineRight(0) <= layout.multiParagraph.width,
            )
        }
    }

    private fun setFourTileContent(fontScale: Float) {
        composeRule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = fontScale)) {
                DastLauncherTheme {
                    ConnectedButtonGroup(
                        options = listOf("Favourite", "Folder", "Edit", "Hide"),
                        selected = "Favourite",
                        onSelect = {},
                        label = { it },
                        modifier = Modifier.padding(horizontal = Spacing.Large),
                        icon = { option, _ ->
                            if (option == "Favourite") {
                                Box(Modifier.size(Sizes.RowIcon))
                            }
                        },
                    )
                }
            }
        }
    }

    private fun textLayoutFor(label: String): TextLayoutResult {
        val results = mutableListOf<TextLayoutResult>()
        val node = composeRule.onNodeWithText(label, useUnmergedTree = true).fetchSemanticsNode()
        val action = node.config[SemanticsActions.GetTextLayoutResult]
        action.action?.invoke(results)
        return results.single()
    }
}
