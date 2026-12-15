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
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsOn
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

    private val labels = listOf("Favourite", "Folder", "Edit", "Hide")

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
    fun actionAndToggleTilesExposeButtonAndCheckboxSemanticsWithoutSelection() {
        composeRule.setContent {
            DastLauncherTheme {
                ConnectedButtonGroup(
                    options = labels,
                    selected = "Favourite",
                    onSelect = {},
                    label = { it },
                    kind = { if (it == "Favourite") ConnectedButtonKind.Toggle else ConnectedButtonKind.Action },
                )
            }
        }

        composeRule.onNodeWithText("Favourite").assertHasRole(Role.Checkbox).assertIsOn()
        for (action in labels.drop(1)) {
            composeRule.onNodeWithText(action)
                .assertHasRole(Role.Button)
                .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Selected))
        }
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

    @Test
    fun favouriteKeepsAirOnBothSidesOfItsLabelAtDefaultFontScale() {
        setFourTileContent(fontScale = 1f)

        val label = composeRule.onNodeWithText("Favourite", useUnmergedTree = true).getUnclippedBoundsInRoot()
        val tile = composeRule.onNodeWithText("Favourite").getUnclippedBoundsInRoot()
        assertTrue("Expected air left of the label", label.left - tile.left >= Spacing.Small)
        assertTrue("Expected air right of the label", tile.right - label.right >= Spacing.Small)
    }

    @Test
    fun tilesAreSeparatedByTheSegmentedGapInOneRowAtDefaultFontScale() {
        setFourTileContent(fontScale = 1f)

        val bounds = labels.map { composeRule.onNodeWithText(it).getUnclippedBoundsInRoot() }
        bounds.zipWithNext().forEach { (left, right) ->
            assertEquals(Spacing.SegmentedGap, right.left - left.right)
            assertEquals(left.top, right.top)
        }
    }

    @Test
    fun fourTileGroupBecomesTwoByTwoKeepingEveryWordWholeAt200FontScale() {
        setFourTileContent(fontScale = 2f)

        val bounds = labels.associateWith { composeRule.onNodeWithText(it).getUnclippedBoundsInRoot() }
        labels.forEach { label ->
            val layout = textLayoutFor(label)
            assertEquals("A single word stays on one line at 200% for $label", 1, layout.lineCount)
            assertFalse("Unexpected ellipsis at 200% for $label", layout.isLineEllipsized(0))
        }
        val favourite = bounds.getValue("Favourite")
        assertEquals(favourite.top, bounds.getValue("Folder").top)
        assertEquals(Spacing.SegmentedGap, bounds.getValue("Edit").top - favourite.bottom)
        assertTrue(bounds.values.all { it.bottom - it.top >= Sizes.MinTouchTarget })
    }

    @Test
    @Config(qualifiers = "w411dp-h640dp-xhdpi")
    fun aLongTranslationWrapsByWordInsteadOfBreakingOneOrCuttingIt() {
        val long = "Přidat do oblíbených"
        composeRule.setContent {
            DastLauncherTheme {
                ConnectedButtonGroup(
                    options = listOf(long, "Složka", "Upravit", "Skrýt"),
                    selected = long,
                    onSelect = {},
                    label = { it },
                    modifier = Modifier.padding(horizontal = Spacing.Large),
                )
            }
        }

        val layout = textLayoutFor(long)
        assertFalse(layout.isLineEllipsized(layout.lineCount - 1))
        for (line in 0 until layout.lineCount) {
            val text = long.substring(layout.getLineStart(line), layout.getLineEnd(line)).trim()
            assertTrue("Line '$text' keeps whole words", text.split(" ").all { it in long.split(" ") })
        }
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
