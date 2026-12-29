package dev.sebesta.dastlauncher.core.designsystem.illustration

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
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
class IllustrationMotionTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun compactPicturesKeepTheirLandscapeProportions() {
        composeRule.setContent {
            DastLauncherTheme(reducedMotion = true) {
                Box(Modifier.fillMaxSize()) {
                    IllustrationImage(Illustration.NoNotifications, Modifier.testTag(PICTURE))
                }
            }
        }
        composeRule.onNodeWithTag(PICTURE).assertWidthIsEqualTo(112.dp).assertHeightIsEqualTo(77.dp)
    }

    @Test
    fun theFlowerTurnsWhileThePictureIsOnScreen() {
        assertFalse(looksTheSameAfterAWhile())
    }

    @Test
    fun theFlowerRestsWhileMostOfThePictureIsOffScreen() {
        assertTrue(looksTheSameAfterAWhile(top = 580.dp))
    }

    @Test
    fun theFlowerRestsWithAnimationsTurnedOff() {
        assertTrue(looksTheSameAfterAWhile(reducedMotion = true))
    }

    private fun looksTheSameAfterAWhile(top: Dp = 0.dp, reducedMotion: Boolean = false): Boolean {
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            DastLauncherTheme(reducedMotion = reducedMotion) {
                Box(Modifier.fillMaxSize()) {
                    IllustrationImage(
                        Illustration.ModesOverview,
                        Modifier.offset(y = top).width(200.dp).testTag(PICTURE),
                    )
                }
            }
        }
        composeRule.mainClock.advanceTimeByFrame()
        val before = pixels()
        composeRule.mainClock.advanceTimeBy(A_WHILE_MILLIS)
        return before.contentEquals(pixels())
    }

    private fun pixels(): IntArray =
        composeRule.onNodeWithTag(PICTURE).captureToImage().toPixelMap().buffer.copyOf()

    private companion object {
        const val PICTURE = "picture"
        const val A_WHILE_MILLIS = 2_000L
    }
}
