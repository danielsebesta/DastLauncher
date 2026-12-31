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

        val left = composeRule.onNodeWithText("C", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.left
        assertEquals(32f, left, 2f)
    }

    @Test
    fun theTextItselfIsReadAsAHeading() {
        composeRule.setContent {
            DastLauncherTheme {
                SectionHeader(text = "C")
            }
        }

        composeRule.onNodeWithText("C").assertIsHeading()
    }
}
