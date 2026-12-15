package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xxhdpi")
class DastButtonSwipeTest {
    @get:Rule
    val compose = createComposeRule()

    private val progress = mutableListOf<Float>()
    private var swipes = 0
    private var thresholds = 0

    private fun show() {
        compose.setContent {
            Box(
                Modifier
                    .size(BUTTON)
                    .testTag(TAG)
                    .dastSwipeUp(
                        thresholdPx = { THRESHOLD_PX },
                        onProgress = { progress += it },
                        onThreshold = { thresholds++ },
                        onSwipe = { swipes++ },
                    ),
            )
        }
    }

    private fun node() = compose.onNodeWithTag(TAG)

    private fun swipe(travel: Float, velocity: Float) =
        isSwipeUp(travelUpPx = travel, velocityUpPxPerSecond = velocity, thresholdPx = 100f, flickPxPerSecond = 900f)

    @Test
    fun theWholeThresholdIsASwipe() {
        assertTrue(swipe(100f, 0f))
        assertFalse(swipe(99f, 0f))
    }

    @Test
    fun aFastFlickOverHalfTheThresholdIsASwipeButASlowOrTinyOneIsNot() {
        assertTrue(swipe(50f, 900f))
        assertFalse(swipe(50f, 899f))
        assertFalse(swipe(49f, 5000f))
    }

    @Test
    fun progressRunsFromZeroToOneAndNeverLeavesThatRange() {
        assertEquals(0f, swipeProgress(travelUpPx = -20f, thresholdPx = 100f), 0f)
        assertEquals(0.5f, swipeProgress(travelUpPx = 50f, thresholdPx = 100f), 0f)
        assertEquals(1f, swipeProgress(travelUpPx = 400f, thresholdPx = 100f), 0f)
        assertEquals(0f, swipeProgress(travelUpPx = 10f, thresholdPx = 0f), 0f)
    }

    @Test
    fun aLongSwipeUpRunsOnceTicksOnceAndTheGlyphComesBackToRest() {
        show()

        node().performTouchInput { swipeUp(startY = centerY, endY = centerY - 300f) }

        assertEquals(1, swipes)
        assertEquals(1, thresholds)
        assertEquals(0f, progress.last(), 0f)
        assertTrue(progress.max() >= 1f)
    }

    @Test
    fun aShortDragAndADownwardDragRunNothingAndAlsoRest() {
        show()

        node().performTouchInput { swipeUp(startY = centerY, endY = centerY - 30f, durationMillis = 800) }
        node().performTouchInput { swipeDown(startY = centerY, endY = centerY + 300f) }

        assertEquals(0, swipes)
        assertEquals(0, thresholds)
        assertEquals(0f, progress.last(), 0f)
    }

    private companion object {
        const val TAG = "swipe"
        const val THRESHOLD_PX = 120f
        val BUTTON = 56.dp
    }
}
