package dev.sebesta.dastlauncher.feature.search

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
internal class SearchKeyboardMoveTest {
    @get:Rule
    val composeRule = createComposeRule()

    private var keyboard by mutableIntStateOf(0)
    private var measures = 0

    @Test
    fun aFieldAtTheBottomFollowsTheKeyboardWithoutMeasuringAgain() {
        show(fieldAtBottom = true)
        assertEquals(0f, gapBelowContent())
        measures = 0

        moveKeyboardTo(120)
        assertEquals(120f, gapBelowContent())
        moveKeyboardTo(KEYBOARD)

        assertEquals(KEYBOARD.toFloat(), gapBelowContent())
        assertEquals(0, measures)
    }

    @Test
    fun aFieldAtTheTopStaysWhereItIs() {
        show(fieldAtBottom = false)
        val top = content().top

        moveKeyboardTo(120)

        assertEquals(top, content().top)
    }

    private fun show(fieldAtBottom: Boolean) {
        val none = WindowInsets(0, 0, 0, 0)
        composeRule.setContent {
            Box(Modifier.fillMaxSize().testTag(ROOT)) {
                Box(
                    Modifier
                        .searchWindowInsetsPadding(
                            fieldAtBottom = fieldAtBottom,
                            statusBars = none,
                            navigationBars = none,
                            displayCutout = none,
                            ime = movingKeyboard,
                            imeTarget = WindowInsets(0, 0, 0, KEYBOARD),
                        )
                        .layout { measurable, constraints ->
                            measures++
                            val placeable = measurable.measure(constraints)
                            layout(placeable.width, placeable.height) { placeable.place(0, 0) }
                        }
                        .fillMaxSize()
                        .testTag(CONTENT),
                )
            }
        }
        composeRule.waitForIdle()
    }

    private fun moveKeyboardTo(bottom: Int) {
        composeRule.runOnIdle { keyboard = bottom }
        composeRule.waitForIdle()
    }

    private fun content(): Rect = composeRule.onNodeWithTag(CONTENT).fetchSemanticsNode().let {
        Rect(it.positionInRoot, Size(it.size.width.toFloat(), it.size.height.toFloat()))
    }

    private fun gapBelowContent(): Float =
        composeRule.onNodeWithTag(ROOT).fetchSemanticsNode().size.height - content().bottom

    private val movingKeyboard = object : WindowInsets {
        override fun getLeft(density: Density, layoutDirection: LayoutDirection) = 0

        override fun getTop(density: Density) = 0

        override fun getRight(density: Density, layoutDirection: LayoutDirection) = 0

        override fun getBottom(density: Density) = keyboard
    }

    private companion object {
        const val KEYBOARD = 300
        const val ROOT = "root"
        const val CONTENT = "content"
    }
}
