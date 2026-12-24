package dev.sebesta.dastlauncher.core.designsystem.illustration

import android.view.View
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.theme.ColorSource
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.testing.awaitFirstFrame
import dev.sebesta.dastlauncher.core.testing.captureRoboImageWhenSettled
import dev.sebesta.dastlauncher.core.testing.screenshotOptions
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w900dp-h960dp-xhdpi")
internal class IllustrationScreenshotTest(private val look: Look) {
    @get:Rule
    val composeRule = createComposeRule()

    private var hostView: View? = null

    @Test
    fun matchesGolden() {
        composeRule.setContent {
            val view = LocalView.current
            SideEffect { hostView = view }
            DastLauncherTheme(
                darkTheme = look.dark,
                pitchBlack = look.black,
                colorSource = ColorSource.Seed(look.seed),
            ) {
                Surface {
                    FlowRow(
                        modifier = Modifier.testTag(SHEET).padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Illustration.entries.forEach { IllustrationImage(it, Modifier.height(200.dp)) }
                    }
                }
            }
        }
        val node = composeRule.onNodeWithTag(SHEET)
        awaitFirstFrame(
            waitForIdle = composeRule::waitForIdle,
            capture = { node.captureToImage().asAndroidBitmap() },
            redraw = { composeRule.runOnUiThread { hostView?.rootView?.invalidate() } },
        )
        node.captureRoboImageWhenSettled(
            filePath = "src/test/screenshots/Illustrations_$look.png",
            roborazziOptions = screenshotOptions(),
            waitForIdle = composeRule::waitForIdle,
        )
    }

    internal enum class Look(val seed: Color, val dark: Boolean = false, val black: Boolean = false) {
        BlueLight(Color(0xFF1A73E8)),
        BlueDark(Color(0xFF1A73E8), dark = true),
        BlueBlack(Color(0xFF1A73E8), dark = true, black = true),
        GreenLight(Color(0xFF3B8E4B)),
        RoseDark(Color(0xFFB8405E), dark = true),
        AmberBlack(Color(0xFFC77700), dark = true, black = true),
    }

    companion object {
        private const val SHEET = "sheet"

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun looks(): List<Look> = Look.entries
    }
}
