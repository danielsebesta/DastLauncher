package dev.sebesta.dastlauncher.core.designsystem.shape

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class MorphingIconShapeTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun aNewTargetMorphsThroughInBetweenOutlinesAndSettlesOnTheTargetShape() {
        var target by mutableStateOf(AppIconShape.Circle)
        val seen = mutableListOf<Shape>()
        composeRule.setContent {
            DastLauncherTheme(reducedMotion = false) { seen += rememberMorphingIconShape(target) }
        }
        composeRule.waitForIdle()
        val atRest = seen.last()
        val before = seen.size

        // Auto-advancing, the test clock composes every frame of the morph until it settles.
        target = AppIconShape.Cookie7
        composeRule.waitForIdle()

        val frames = seen.drop(before)
        val inBetween = frames.dropLast(1).filterNot { it == atRest }.distinct()
        assertTrue("in-between outlines: ${inBetween.size} of ${frames.size} frames", inBetween.size >= 2)
        assertTrue(inBetween.all { it.createOutline(BOX, LayoutDirection.Ltr, Density(1f)) is Outline.Generic })
        assertNotEquals(atRest, seen.last())
    }

    private companion object {
        val BOX = Size(100f, 100f)
    }
}
