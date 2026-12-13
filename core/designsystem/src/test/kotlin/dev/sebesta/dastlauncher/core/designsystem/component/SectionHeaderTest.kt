package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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
    fun aHeadingWithNoInsetStartsAtTheScrimInset() {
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
        val heading = composeRule.onNodeWithContentDescription("Numbers and symbols", useUnmergedTree = false)
            .fetchSemanticsNode()
        assertTrue(SemanticsProperties.Heading in heading.config)
        // Only the wallpaper text's own 4 dp scrim inset remains: 8 px at xhdpi.
        val left = composeRule.onNodeWithText("#", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.left
        assertEquals(8f, left, 2f)
    }

    @Test
    fun theDefaultInsetMatchesTheRowInset() {
        composeRule.setContent {
            DastLauncherTheme {
                SectionHeader(text = "C")
            }
        }

        // Default 16 dp inset plus the 4 dp scrim inset: 40 px at xhdpi.
        val left = composeRule.onNodeWithText("C", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.left
        assertEquals(40f, left, 2f)
    }
}
