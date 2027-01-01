package dev.sebesta.dastlauncher.core.designsystem.shape

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MorphingIconShapeTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun aNewTargetMorphsThroughInBetweenOutlinesAndSettlesOnTheTargetShape() {
        var target by mutableStateOf(AppIconShape.Circle)
        val seen = mutableListOf<Shape>()
        lateinit var circle: Shape
        lateinit var cookie: Shape
        composeRule.setContent {
            DastLauncherTheme(reducedMotion = false) {
                seen += rememberMorphingIconShape(target)
                circle = AppIconShape.Circle.toShape()
                cookie = AppIconShape.Cookie7.toShape()
            }
        }
        composeRule.waitForIdle()
        val shape = seen.last()
        assertEquals(circle.bounds(), shape.bounds())
        composeRule.mainClock.autoAdvance = false

        target = AppIconShape.Cookie7
        Snapshot.sendApplyNotifications()
        val outlines = List(8) {
            composeRule.mainClock.advanceTimeByFrame()
            shape.path()
        }

        assertTrue(outlines.distinct().size > 2)
        composeRule.mainClock.autoAdvance = true
        composeRule.waitForIdle()
        assertEquals(cookie.path(), shape.path())
        assertEquals("the shape object stays the same", 1, seen.distinct().size)
    }

    private fun Shape.outline() = createOutline(BOX, LayoutDirection.Ltr, Density(1f))

    private fun Shape.bounds() = outline().bounds

    private fun Shape.path(): List<Float> {
        val path = Path().apply { addOutline(outline()) }
        val measure = PathMeasure().apply { setPath(path, forceClosed = false) }
        return List(SAMPLES) { measure.getPosition(measure.length * it / SAMPLES) }.flatMap { listOf(it.x, it.y) }
    }

    private companion object {
        const val SAMPLES = 24
        val BOX = Size(100f, 100f)
    }
}
