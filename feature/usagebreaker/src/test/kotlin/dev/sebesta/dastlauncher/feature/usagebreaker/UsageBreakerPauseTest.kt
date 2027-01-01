package dev.sebesta.dastlauncher.feature.usagebreaker

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xhdpi")
class UsageBreakerPauseTest {
    @get:Rule
    val compose = createComposeRule()

    @Before
    fun holdTheClock() {
        compose.mainClock.autoAdvance = false
    }

    @Test
    fun theWordsFollowTheBreathAndTheAppOpensOnlyAfterIt() {
        show(reducedMotion = false)
        compose.mainClock.advanceTimeBy(1_000)
        compose.onNodeWithText("Breathe in").assertExists()
        compose.onNodeWithText("Open app").assertIsNotEnabled()

        compose.mainClock.advanceTimeBy(2_800)
        compose.onNodeWithText("Breathe out").assertExists()
        compose.onNodeWithText("Open app").assertIsNotEnabled()

        compose.mainClock.advanceTimeBy(1_500)
        compose.onNodeWithText("Open app").assertIsEnabled()
    }

    @Test
    fun withReducedMotionThePauseStillEnds() {
        show(reducedMotion = true)
        compose.mainClock.advanceTimeBy(4_500)
        compose.onNodeWithText("Open app").assertIsNotEnabled()

        compose.mainClock.advanceTimeBy(1_000)
        compose.onNodeWithText("Open app").assertIsEnabled()
    }

    @Test
    fun theButtonSaysHowLongIsLeft() {
        show(reducedMotion = false)
        compose.mainClock.advanceTimeBy(1_500)

        val button = compose.onNodeWithText("Open app").fetchSemanticsNode()
        assertEquals("Available in 4s", button.config[SemanticsProperties.StateDescription])
    }

    private fun show(reducedMotion: Boolean) {
        compose.setContent {
            DastLauncherTheme(reducedMotion = reducedMotion) { UsageBreakerPause(appLabel = "News", onEvent = {}) }
        }
    }
}
