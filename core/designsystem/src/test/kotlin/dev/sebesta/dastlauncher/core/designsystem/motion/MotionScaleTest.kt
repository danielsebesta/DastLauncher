package dev.sebesta.dastlauncher.core.designsystem.motion

import androidx.activity.ComponentActivity
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.time.Duration.Companion.milliseconds

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MotionScaleTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun `scaledMotionDuration maps 0 to instant, 0_5 to half, and 1 to full`() {
        val base = 400.milliseconds

        assertEquals(0.milliseconds, scaledMotionDuration(base, scaleFactor = 0f))
        assertEquals(200.milliseconds, scaledMotionDuration(base, scaleFactor = 0.5f))
        assertEquals(400.milliseconds, scaledMotionDuration(base, scaleFactor = 1f))
    }

    @Test
    fun `scaledMotionDurationMillis maps 0 to instant, 0_5 to half, and 1 to full`() {
        assertEquals(0, scaledMotionDurationMillis(400, scaleFactor = 0f))
        assertEquals(200, scaledMotionDurationMillis(400, scaleFactor = 0.5f))
        assertEquals(400, scaledMotionDurationMillis(400, scaleFactor = 1f))
        assertEquals(0, scaledMotionDurationMillis(400, scaleFactor = -1f))
    }

    @Test
    fun `reducedMotion forces instant duration even at full scale`() {
        assertEquals(0.milliseconds, scaledMotionDuration(400.milliseconds, scaleFactor = 1f, reducedMotion = true))
        assertEquals(0, scaledMotionDurationMillis(400, scaleFactor = 1f, reducedMotion = true))
    }

    @Test
    fun `motionDurationScale reads scale from coroutine context and defaults to 1`() {
        assertEquals(1f, EmptyCoroutineContext.motionDurationScale(), 0f)
        val halfScale = object : MotionDurationScale {
            override val scaleFactor: Float = 0.5f
        }
        assertEquals(0.5f, halfScale.motionDurationScale(), 0f)
    }

    @Test
    fun `RetainedAnimatedVisibility keeps last valid content composed during exit and clears after settle`() {
        var shown by mutableStateOf<String?>("Hello")
        compose.setContent {
            DastLauncherTheme(reducedMotion = false) {
                val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
                RetainedAnimatedVisibility(
                    value = shown,
                    enter = fadeIn(effects),
                    exit = fadeOut(effects),
                ) { text ->
                    Text(text)
                }
            }
        }
        compose.onNodeWithText("Hello").assertIsDisplayed()

        compose.mainClock.autoAdvance = false
        shown = null
        compose.mainClock.advanceTimeByFrame()
        compose.mainClock.advanceTimeByFrame()
        compose.onNodeWithText("Hello").assertExists()

        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        compose.onNodeWithText("Hello").assertDoesNotExist()
    }

    @Test
    fun `RetainedAnimatedVisibility switches instantly under reducedMotion`() {
        var shown by mutableStateOf<String?>(null)
        compose.setContent {
            DastLauncherTheme(reducedMotion = true) {
                val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
                RetainedAnimatedVisibility(
                    value = shown,
                    enter = fadeIn(effects),
                    exit = fadeOut(effects),
                ) { text ->
                    Text(text)
                }
            }
        }
        compose.onNodeWithText("Instant").assertDoesNotExist()

        shown = "Instant"
        compose.waitForIdle()
        compose.onNodeWithText("Instant").assertIsDisplayed()

        shown = null
        compose.waitForIdle()
        compose.onNodeWithText("Instant").assertDoesNotExist()
    }

    @Test
    fun `AnimatedStateContent keeps exiting phase state during crossfade and updates same phase in place`() {
        var state by mutableStateOf(Pair("A", "First"))
        var phaseTransitions = 0
        compose.setContent {
            DastLauncherTheme(reducedMotion = false) {
                val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
                AnimatedStateContent(
                    state = state,
                    key = { it.first },
                    transitionSpec = {
                        if (initialState != targetState) phaseTransitions++
                        fadeIn(effects) togetherWith fadeOut(effects)
                    },
                ) { _, pair ->
                    Text(pair.second)
                }
            }
        }
        compose.onNodeWithText("First").assertIsDisplayed()

        // Same-phase updates must replace text without starting a phase transition.
        state = "A" to "Updated"
        compose.waitForIdle()
        compose.onNodeWithText("Updated").assertIsDisplayed()
        assertEquals(0, phaseTransitions)

        // Phase change keeps old content alive mid-transition then settles on new phase.
        compose.mainClock.autoAdvance = false
        Snapshot.withMutableSnapshot { state = "B" to "Second" }
        compose.mainClock.advanceTimeByFrame()
        compose.mainClock.advanceTimeByFrame()
        compose.onNodeWithText("Updated").assertExists()
        compose.onNodeWithText("Second").assertExists()

        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        compose.onNodeWithText("Updated").assertDoesNotExist()
        compose.onNodeWithText("Second").assertIsDisplayed()
        assertTrue(phaseTransitions > 0)
    }
}
