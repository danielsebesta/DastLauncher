package dev.sebesta.dastlauncher.feature.home.demo

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h400dp-mdpi")
class HomeDemoLoopTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private var bubbleColour = 0

    @Test
    fun theLoopRunsWhereItDidAfterTheRailWasPulledPastItsTop() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            DastLauncherTheme {
                bubbleColour = MaterialTheme.colorScheme.primary.toArgb()
                Box(Modifier.testTag(DEMO_TAG)) {
                    HomeDemoCard(HomeDemoSections.Letters, "", Modifier.width(340.dp).height(300.dp))
                }
            }
        }
        compose.mainClock.advanceTimeBy(FIRST_FRAMES_MILLIS)

        val afterAShortTouch = bubbleHeightsAfterTouching(0.72f, 0.7f)
        val afterAPull = bubbleHeightsAfterTouching(0.4f, 0.01f)

        assertTrue("$afterAShortTouch", afterAShortTouch.distinct().size == afterAShortTouch.size)
        assertEquals(afterAShortTouch, afterAPull)
    }

    private fun bubbleHeightsAfterTouching(vararg shares: Float): List<Int> {
        val demo = compose.onNodeWithTag(DEMO_TAG)
        demo.performTouchInput { down(Offset(width - 20f, height * 0.7f)) }
        shares.forEach { share ->
            compose.mainClock.advanceTimeBy(FIRST_FRAMES_MILLIS)
            demo.performTouchInput { moveTo(Offset(width - 20f, height * share)) }
        }
        compose.mainClock.advanceTimeBy(FIRST_FRAMES_MILLIS)
        demo.performTouchInput { up() }
        compose.mainClock.advanceTimeBy(PAUSE_MILLIS)
        return List(SAMPLES) {
            compose.mainClock.advanceTimeBy(SAMPLE_MILLIS)
            compose.runOnUiThread(::bubbleHeight)
        }
    }

    private fun bubbleHeight(): Int {
        val view = compose.activity.window.decorView
        val picture = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(picture))
        val pixels = IntArray(picture.width * picture.height)
        picture.getPixels(pixels, 0, picture.width, 0, 0, picture.width, picture.height)
        val rows = pixels.indices.filter { pixels[it] == bubbleColour }.map { it / picture.width }
        assertTrue("the bubble is drawn", rows.size > BUBBLE_PIXELS)
        return rows.average().toInt()
    }

    private companion object {
        const val DEMO_TAG = "demo"
        const val FIRST_FRAMES_MILLIS = 100L
        const val PAUSE_MILLIS = 3_500L
        const val SAMPLES = 3
        const val SAMPLE_MILLIS = 700L
        const val BUBBLE_PIXELS = 200
    }
}
