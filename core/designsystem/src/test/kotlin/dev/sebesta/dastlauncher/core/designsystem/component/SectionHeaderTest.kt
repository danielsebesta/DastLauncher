package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.testing.assertIsHeading
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The design-system section heading: heading semantics, its spoken description, and its inset. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xhdpi")
class SectionHeaderTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun aHeadingWithNoInsetStartsAtTheEdge() {
        composeRule.setContent {
            DastLauncherTheme {
                SectionHeader(
                    text = "#",
                    contentDescription = "Numbers and symbols",
                    contentPadding = PaddingValues(),
                )
            }
        }

        composeRule.onNodeWithContentDescription("Numbers and symbols").assertExists()
        composeRule.onNodeWithContentDescription("Numbers and symbols", useUnmergedTree = false)
            .assertIsHeading()
        // The wallpaper text has no inset of its own, so the letter sits on the rows' icon axis.
        val left = composeRule.onNodeWithText("#", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.left
        assertEquals(0f, left, 2f)
    }

    @Test
    fun theDefaultInsetMatchesTheRowInset() {
        composeRule.setContent {
            DastLauncherTheme {
                SectionHeader(text = "C")
            }
        }

        // The default 16 dp inset, where a design-system row starts its icon: 32 px at xhdpi.
        val left = composeRule.onNodeWithText("C", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.left
        assertEquals(32f, left, 2f)
    }
}
