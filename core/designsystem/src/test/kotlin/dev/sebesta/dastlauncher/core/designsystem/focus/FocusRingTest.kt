package dev.sebesta.dastlauncher.core.designsystem.focus

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.component.AppRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The focus ring shows for keyboard focus, on every control that takes the theme's indication, and not for touch. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xhdpi")
class FocusRingTest {
    @get:Rule
    val composeRule = createComposeRule()

    private var secondary: Color = Color.Unspecified
    private var inputMode: InputModeManager? = null

    @Composable
    private fun Scene(content: @Composable () -> Unit) {
        DastLauncherTheme(darkTheme = false) {
            secondary = MaterialTheme.colorScheme.secondary
            inputMode = LocalInputModeManager.current
            Box(Modifier.size(300.dp).padding(RING_ROOM)) { content() }
        }
    }

    @Test
    fun aButtonShowsTheRingOnceFocusedByKeyboard() {
        composeRule.setContent { Scene { Button(onClick = {}, modifier = Modifier.focusRing()) { Text("Open") } } }
        val button = composeRule.onNodeWithText("Open")

        assertNotEquals("no ring at rest", secondary, ringPixel(button))
        focusByKeyboard(button)
        button.assertIsFocused()

        assertEquals(secondary, ringPixel(button))
    }

    @Test
    fun aPlainClickableShowsTheRingToo() {
        composeRule.setContent {
            Scene { Box(Modifier.size(80.dp).clickable {}.semantics { contentDescription = "Plain" }) }
        }
        val box = composeRule.onNodeWithContentDescription("Plain")
        focusByKeyboard(box)
        box.assertIsFocused()
        assertEquals(secondary, ringPixel(box, inside = true))
    }

    @Test
    fun touchModeNeverDrawsTheRing() {
        composeRule.setContent { Scene { Button(onClick = {}, modifier = Modifier.focusRing()) { Text("Open") } } }
        val button = composeRule.onNodeWithText("Open")

        button.performClick()
        composeRule.waitForIdle()

        assertNotEquals(secondary, ringPixel(button))
    }

    @Test
    fun aWallpaperRowShowsTheRingInTheOnWallpaperTone() {
        composeRule.setContent {
            Scene { AppRow(label = "Phone", onClick = {}, icon = { Box(Modifier.size(24.dp)) }) }
        }
        val row = composeRule.onNodeWithText("Phone")

        val atRest = ringPixel(row)
        focusByKeyboard(row)

        assertNotEquals(atRest, ringPixel(row))
    }

    /**
     * The first key press puts a window into keyboard input mode, and only in that mode can a clickable take focus;
     * [node] then gets the focus a Tab would have given it. The test host does not route a key to the mode switch,
     * so the switch is made the way the window makes it.
     */
    private fun focusByKeyboard(node: SemanticsNodeInteraction) {
        composeRule.runOnUiThread { inputMode?.requestInputMode(InputMode.Keyboard) }
        node.performSemanticsAction(SemanticsActions.RequestFocus)
        composeRule.waitForIdle()
    }

    /**
     * The pixel in the middle of the ring's left edge: half its width outside a control that draws its ring around
     * itself, inside one whose container clips (the halo and half the ring in from the edge).
     */
    private fun ringPixel(node: SemanticsNodeInteraction, inside: Boolean = false): Color {
        val bounds = node.fetchSemanticsNode().boundsInRoot
        val density = composeRule.density
        val x = if (inside) {
            bounds.left + with(density) { (FocusRing.HaloWidth + FocusRing.Width / 2).toPx() }
        } else {
            bounds.left - with(density) { (FocusRing.Offset + FocusRing.Width / 2).toPx() }
        }
        val image = composeRule.onRoot().captureToImage().toPixelMap()
        return image[x.toInt(), bounds.center.y.toInt()]
    }

    private companion object {
        val RING_ROOM = 24.dp
    }
}
