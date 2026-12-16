package dev.sebesta.dastlauncher.feature.apppopup.ui

import android.content.Context
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.toSize
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.feature.apppopup.R
import dev.sebesta.dastlauncher.feature.apppopup.ScreenTimeInfo
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * At 200 % font the Screen time label keeps its line and "Grant usage access" moves under it, instead of the label
 * wrapping one or two letters per line beside the button (final emulator pass, BUG-6).
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ScreenTimeRowLargeTextTest {
    @get:Rule
    val compose = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()

    private fun show(fontScale: Float) {
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale)) {
                DastLauncherTheme {
                    AppSheetPage(
                        content = sampleApp().copy(
                            screenTime = ScreenTimeInfo(minutesToday = null, usageAccessGranted = false),
                        ),
                        onEvent = {},
                        onOverlay = {},
                    )
                }
            }
        }
        compose.waitForIdle()
    }

    private fun bounds(id: Int) = compose.onNodeWithText(context.getString(id), useUnmergedTree = true)
        .fetchSemanticsNode()
        .let { node -> Rect(node.positionInRoot, node.size.toSize()) }

    @Test
    fun atDoubleFontTheLabelKeepsOneLineAndTheButtonSitsUnderIt() {
        show(fontScale = 2f)

        val label = bounds(R.string.apppopup_screen_time)
        val grant = bounds(R.string.apppopup_grant_usage_access)
        assertTrue("label wraps: $label", label.height < grant.height * 1.5f)
        assertTrue("button beside the label: $label / $grant", grant.top >= label.bottom)
        val touch = compose.onNodeWithText(context.getString(R.string.apppopup_grant_usage_access))
            .fetchSemanticsNode()
            .touchBoundsInRoot
        val minTouch = with(compose.density) { Sizes.MinTouchTarget.toPx() }
        assertTrue("button target $touch", touch.height >= minTouch && touch.width >= minTouch)
    }

    @Test
    fun atNormalFontTheButtonStaysBesideTheLabel() {
        show(fontScale = 1f)

        val label = bounds(R.string.apppopup_screen_time)
        val grant = bounds(R.string.apppopup_grant_usage_access)
        assertTrue("button under the label: $label / $grant", grant.top < label.bottom)
        assertTrue(grant.left > label.right)
    }
}
