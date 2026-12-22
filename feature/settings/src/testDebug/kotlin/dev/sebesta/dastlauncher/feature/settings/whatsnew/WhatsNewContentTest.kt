package dev.sebesta.dastlauncher.feature.settings.whatsnew

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
internal class WhatsNewContentTest {
    @get:Rule
    val composeRule = createComposeRule()

    private var closed = 0

    @Test
    fun oneTapOnTheButtonCloses() {
        show()

        composeRule.onNodeWithText("Got it").performClick()

        assertEquals(1, closed)
    }

    @Test
    fun oneTapOnTheCrossCloses() {
        show()

        composeRule.onNodeWithContentDescription("Close").performClick()

        assertEquals(1, closed)
    }

    @Test
    fun aLongListScrollsWhileTheButtonStays() {
        show()

        composeRule.onNodeWithText("Entry 29").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Got it").assertIsDisplayed()
    }

    private fun show() = composeRule.setContent {
        DastLauncherTheme {
            WhatsNewContent(
                WhatsNewState(
                    versionName = "0.1.5",
                    latest = ChangelogMarkdown.parse(List(30) { "- Entry $it" }.joinToString("\n")),
                ),
                onClose = { closed++ },
            )
        }
    }
}
