package dev.sebesta.dastlauncher.feature.widgets.ui

import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.testing.awaitFirstFrame
import dev.sebesta.dastlauncher.data.widgets.WidgetStackLimits
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h720dp-hdpi")
class StackIndicatorTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val rows = (2..WidgetStackLimits.MAX_WIDGETS).flatMap { count ->
        List(count) { current -> count to current }
    }

    @Test
    fun eachVisibleDotOpensItsPageFromEveryStartingPage() {
        checkDots(LayoutDirection.Ltr)
    }

    @Test
    fun eachVisibleDotOpensItsPageFromEveryStartingPageInRtl() {
        checkDots(LayoutDirection.Rtl)
    }

    private fun checkDots(direction: LayoutDirection) {
        val clicks = mutableListOf<Int>()
        compose.setContent {
            DastLauncherTheme {
                CompositionLocalProvider(LocalLayoutDirection provides direction) {
                    Column(
                        modifier = Modifier.width(264.dp).background(Color.Gray).testTag("indicators"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        rows.forEach { (count, current) ->
                            StackIndicator(count, current, position = { current.toFloat() }, onPage = clicks::add)
                        }
                    }
                }
            }
        }
        val indicators = compose.onNodeWithTag("indicators")
        awaitFirstFrame(
            waitForIdle = compose::waitForIdle,
            capture = { indicators.captureToImage().asAndroidBitmap() },
            redraw = { compose.runOnUiThread { compose.activity.window.decorView.invalidate() } },
        )
        val bitmap = indicators.captureToImage().asAndroidBitmap()
        val rowHeight = bitmap.height / rows.size
        rows.forEachIndexed { index, (count, current) ->
            val y = index * rowHeight + rowHeight / 2
            val dots = bitmap.dotCenters(y)
            assertEquals(count, dots.size)
            val ordered = if (direction == LayoutDirection.Rtl) dots.reversed() else dots
            clicks.clear()
            indicators.performTouchInput {
                ordered.forEach { x -> click(Offset(x, y.toFloat())) }
            }
            compose.waitForIdle()
            assertEquals("From page $current of $count in $direction", (0 until count).toList(), clicks)
        }
    }

    private fun Bitmap.dotCenters(y: Int): List<Float> {
        val background = getPixel(0, y)
        val edges = (1 until width).filter { x ->
            (getPixel(x, y) == background) != (getPixel(x - 1, y) == background)
        }
        return edges.chunked(2) { (left, right) -> (left + right) / 2f }
    }
}
