package dev.sebesta.dastlauncher.feature.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.settings.ui.IconShapeCarousel
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The arrows are the non-gesture way through the shapes; they stop at both ends. */
@RunWith(RobolectricTestRunner::class)
internal class IconShapeCarouselTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun theArrowsStepThroughTheShapesAndStopAtTheEnds() {
        var index by mutableIntStateOf(0)
        composeRule.setContent {
            DastLauncherTheme { IconShapeCarousel(index = index, onIndexChange = { index = it }) }
        }

        composeRule.onNodeWithContentDescription("Previous shape").assertIsNotEnabled()
        composeRule.onNodeWithContentDescription("Next shape").performClick()
        composeRule.onNodeWithText("Circle").assertExists()
        assertEquals(AppIconShape.Circle.ordinal, index)

        index = AppIconShape.entries.lastIndex
        composeRule.waitForIdle()
        composeRule.onNodeWithContentDescription("Next shape").assertIsNotEnabled()
    }
}
