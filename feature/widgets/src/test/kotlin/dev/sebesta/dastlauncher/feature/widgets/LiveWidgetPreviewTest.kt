package dev.sebesta.dastlauncher.feature.widgets

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetSizeHint
import dev.sebesta.dastlauncher.feature.widgets.ui.naturalWidth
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

    private fun show(natural: DpSize): SemanticsNode {
        compose.setContent {
            Box(Modifier.size(200.dp, 100.dp)) {
                Box(Modifier.scaledDownFrom(natural)) { Box(Modifier.fillMaxSize().testTag("widget")) }
            }
        }
        return compose.onNodeWithTag("widget").fetchSemanticsNode()
    }

    @Test
    fun aLargeWidgetIsShrunkAsAWhole() {
        val widget = show(DpSize(320.dp, 200.dp))

        assertEquals(IntSize(320, 200), widget.size)
        assertEquals(Size(160f, 100f), widget.boundsInRoot.size)
    }

    @Test
    fun aSmallWidgetKeepsItsSize() {
        val widget = show(DpSize(80.dp, 64.dp))

        assertEquals(IntSize(80, 64), widget.size)
        assertEquals(Size(80f, 64f), widget.boundsInRoot.size)
    }

    @Test
    fun aWidgetThatDeclaresAnImpossibleWidthCanStillBeMeasured() {
        val width = naturalWidth(WidgetSizeHint.Cells(columns = 4_000, rows = 1))

        assertEquals(960.dp, width)
        assertEquals(200f, show(DpSize(width, 80.dp)).boundsInRoot.width)
    }

    @Test
    fun aWidgetWithoutAWidthIsShownOneCellWide() {
        assertEquals(80.dp, naturalWidth(WidgetSizeHint.Dp(width = 0, height = 40)))
        assertEquals(110.dp, naturalWidth(WidgetSizeHint.Dp(width = 110, height = 40)))
    }
}
