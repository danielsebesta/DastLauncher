package dev.sebesta.dastlauncher.feature.widgets

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.feature.widgets.ui.scaledDownFrom
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h640dp-mdpi")
class LiveWidgetPreviewTest {
    @get:Rule
    val compose = createComposeRule()

    private fun shownSizeOf(natural: DpSize): Pair<Float, Float> {
        compose.setContent {
            Box(Modifier.size(200.dp, 100.dp)) {
                Box(Modifier.scaledDownFrom(natural)) { Box(Modifier.fillMaxSize().testTag("widget")) }
            }
        }
        val bounds = compose.onNodeWithTag("widget").fetchSemanticsNode().boundsInRoot
        return bounds.width to bounds.height
    }

    @Test
    fun aLargeWidgetIsShrunkAsAWhole() {
        assertEquals(160f to 100f, shownSizeOf(DpSize(320.dp, 200.dp)))
    }

    @Test
    fun aSmallWidgetKeepsItsSize() {
        assertEquals(80f to 64f, shownSizeOf(DpSize(80.dp, 64.dp)))
    }
}
