package dev.sebesta.dastlauncher.feature.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.testing.ScreenshotVariant
import dev.sebesta.dastlauncher.core.testing.screenshotOptions
import dev.sebesta.dastlauncher.data.widgets.WidgetHeightBounds
import dev.sebesta.dastlauncher.feature.widgets.ui.WidgetOptionsContent
import dev.sebesta.dastlauncher.feature.widgets.ui.WidgetResizeFrame
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Records the widget options in their full and fixed-height forms and the resize frame around a stand-in widget,
 * in light and dark. Record with `./gradlew :feature:widgets:recordRoborazziDebug`; any other test run compares
 * against the goldens in `src/test/screenshots`.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h720dp-xhdpi")
internal class WidgetOptionsScreenshotTest(
    private val scene: OptionsScene,
    private val variant: ScreenshotVariant,
) {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun matchesGolden() {
        composeRule.setContent {
            DastLauncherTheme(darkTheme = variant.darkTheme) {
                // A Surface, not a plain background: it provides the content colour the sheet and home surface
                // provide in the real composition, so dark variants stay readable.
                Surface(
                    color = MaterialTheme.colorScheme.background,
                    modifier = Modifier.fillMaxWidth().testTag(SCREEN_TAG),
                ) {
                    scene.Content()
                }
            }
        }
        composeRule.onNodeWithTag(SCREEN_TAG).captureRoboImage(
            filePath = "src/test/screenshots/WidgetOptions${scene.name}_${variant.name}.png",
            roborazziOptions = screenshotOptions(),
        )
    }

    internal enum class OptionsScene(val label: String) {
        Full("Weather"),
        FixedHeight("Clock"),
        ResizeFrame("Weather"),
    }

    @Composable
    private fun OptionsScene.Content() {
        when (this) {
            OptionsScene.Full -> WidgetOptionsContent(
                label = label,
                canResize = true,
                canReconfigure = true,
                onResize = {},
                onReconfigure = {},
                onReplace = {},
                onRemove = {},
            )

            OptionsScene.FixedHeight -> WidgetOptionsContent(
                label = label,
                canResize = false,
                canReconfigure = false,
                onResize = {},
                onReconfigure = {},
                onReplace = {},
                onRemove = {},
            )

            OptionsScene.ResizeFrame -> WidgetResizeFrame(
                currentHeightDp = CURRENT_DP,
                bounds = WidgetHeightBounds(minDp = MIN_DP, maxDp = MAX_DP),
                onHeightChange = {},
                onDone = {},
            ) { heightDp ->
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(heightDp.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                )
            }
        }
    }

    private companion object {
        const val SCREEN_TAG = "screen"
        const val MIN_DP = 64
        const val MAX_DP = 240
        const val CURRENT_DP = 120

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} {1}")
        fun parameters(): List<Array<Any>> = OptionsScene.entries.flatMap { scene ->
            listOf(ScreenshotVariant.Light, ScreenshotVariant.Dark).map { variant -> arrayOf(scene, variant) }
        }
    }
}
