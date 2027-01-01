package dev.sebesta.dastlauncher.feature.mediacard

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.mediacard.preview.MediaCardPreviewData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xhdpi")
class MediaCardOpeningTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun theFirstCardOpensInsteadOfJumping() {
        compose.mainClock.autoAdvance = false
        compose.setContent { AppearingCard(reducedMotion = false) }
        val tops = List(6) {
            compose.mainClock.advanceTimeByFrame()
            topOfTheRest()
        }
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()

        val open = topOfTheRest()
        assertTrue(tops.toString(), tops.any { it > 0f && it < open })
    }

    @Test
    fun aCardThatWasOpenIsNotOpenedAgainAfterTurningThePhone() {
        val restoration = StateRestorationTester(compose)
        restoration.setContent { AppearingCard(reducedMotion = false) }
        compose.waitForIdle()
        val open = topOfTheRest()

        compose.mainClock.autoAdvance = false
        restoration.emulateSavedInstanceStateRestore()

        assertEquals(open, topOfTheRest(), 0f)
    }

    @Test
    fun withReducedMotionTheCardIsThereAtOnce() {
        compose.mainClock.autoAdvance = false
        compose.setContent { AppearingCard(reducedMotion = true) }
        repeat(3) { compose.mainClock.advanceTimeByFrame() }
        val early = topOfTheRest()
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()

        assertTrue(early > 0f)
        assertEquals(topOfTheRest(), early, 0f)
    }

    @Composable
    private fun AppearingCard(reducedMotion: Boolean) = DastLauncherTheme(reducedMotion = reducedMotion) {
        Column {
            MediaCard(MediaCardPreviewData.playing.copy(motion = MediaCardMotion.Appearing), onEvent = {})
            Text("Below")
        }
    }

    private fun topOfTheRest(): Float = compose.onNodeWithText("Below").fetchSemanticsNode().boundsInRoot.top
}
