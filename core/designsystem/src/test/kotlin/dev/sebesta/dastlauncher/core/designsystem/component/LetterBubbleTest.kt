package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onRoot
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The design-system letter bubble: a glyph can stand in for the letter, and neither is announced, because the
 * rail owns the accessible value.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xhdpi")
class LetterBubbleTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun aGlyphStandsInForTheLetter() {
        var glyphDrawn = false
        composeRule.setContent {
            DastLauncherTheme {
                LetterBubble(
                    letter = "A",
                    glyph = {
                        glyphDrawn = true
                        Box(Modifier.size(Sizes.RowIcon))
                    },
                )
            }
        }

        assertTrue(glyphDrawn)
        composeRule.onAllNodesWithText("A").assertCountEquals(0)
    }

    @Test
    fun theLetterIsDrawnButNotAnnounced() {
        composeRule.setContent {
            DastLauncherTheme {
                LetterBubble(letter = "A")
            }
        }

        composeRule.onRoot().assertExists()
        composeRule.onAllNodesWithText("A").assertCountEquals(0)
    }
}
