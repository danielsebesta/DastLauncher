package dev.sebesta.dastlauncher.core.ui.back

import androidx.activity.BackEventCompat
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The predictive back preview follows the finger, eases back when the gesture is cancelled and keeps a commit. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BackPreviewTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private lateinit var preview: BackPreview
    private var backs = 0

    private fun show() {
        compose.setContent {
            preview = rememberBackPreview()
            BackPreviewHandler(preview) { backs++ }
            Box(Modifier)
        }
        compose.waitForIdle()
    }

    private fun backEvent(progress: Float) = BackEventCompat(0f, 0f, progress, BackEventCompat.EDGE_LEFT)

    private fun swipeTo(progress: Float) {
        compose.runOnUiThread {
            val dispatcher = compose.activity.onBackPressedDispatcher
            dispatcher.dispatchOnBackStarted(backEvent(0f))
            dispatcher.dispatchOnBackProgressed(backEvent(progress))
        }
        compose.waitForIdle()
    }

    @Test
    fun previewFollowsTheGesture() {
        show()

        swipeTo(GESTURE_PROGRESS)

        assertEquals(GESTURE_PROGRESS, preview.progress, TOLERANCE)
    }

    @Test
    fun cancelledGestureEasesBackToRestInsteadOfJumping() {
        show()
        swipeTo(GESTURE_PROGRESS)
        compose.mainClock.autoAdvance = false

        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.dispatchOnBackCancelled() }
        compose.mainClock.advanceTimeByFrame()
        val firstFrame = preview.progress
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()

        assertTrue("progress one frame after the cancel: $firstFrame", firstFrame > 0f)
        assertTrue("progress one frame after the cancel: $firstFrame", firstFrame <= GESTURE_PROGRESS)
        assertEquals(0f, preview.progress, TOLERANCE)
        assertEquals(0, backs)
    }

    @Test
    fun committedGestureRunsBackOnceAndKeepsItsProgressUntilReset() {
        show()
        swipeTo(GESTURE_PROGRESS)

        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.waitForIdle()

        assertEquals(1, backs)
        assertEquals(GESTURE_PROGRESS, preview.progress, TOLERANCE)

        compose.runOnUiThread { preview.reset() }
        compose.waitForIdle()

        assertEquals(0f, preview.progress, TOLERANCE)
    }

    private companion object {
        const val GESTURE_PROGRESS = 0.6f
        const val TOLERANCE = 0.001f
    }
}
