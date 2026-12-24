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
import dev.sebesta.dastlauncher.feature.widgets.ui.naturalSize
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
    fun aWidgetThatDeclaresAnImpossibleSizeCanStillBeMeasured() {
        val size = naturalSize(WidgetSizeHint.Cells(columns = 4_000, rows = 4_000), heightDp = 320_000)

        assertEquals(DpSize(960.dp, 960.dp), size)
        assertEquals(Size(100f, 100f), show(size).boundsInRoot.size)
    }

    @Test
    fun aWidgetWithoutAWidthIsShownOneCellWide() {
        assertEquals(DpSize(80.dp, 40.dp), naturalSize(WidgetSizeHint.Dp(width = 0, height = 40), heightDp = 40))
        assertEquals(DpSize(110.dp, 40.dp), naturalSize(WidgetSizeHint.Dp(width = 110, height = 40), heightDp = 40))
    }
}
