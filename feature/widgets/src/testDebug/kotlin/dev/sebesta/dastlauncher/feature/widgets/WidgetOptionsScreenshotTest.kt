package dev.sebesta.dastlauncher.feature.widgets

import android.view.View
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.testing.ScreenshotVariant
import dev.sebesta.dastlauncher.core.testing.awaitFirstFrame
import dev.sebesta.dastlauncher.core.testing.captureNodeImageWhenSettled
import dev.sebesta.dastlauncher.core.testing.screenshotOptions
import dev.sebesta.dastlauncher.data.widgets.WidgetHeightBounds
import dev.sebesta.dastlauncher.feature.widgets.ui.StackEditorContent
import dev.sebesta.dastlauncher.feature.widgets.ui.WidgetOptionsContent
import dev.sebesta.dastlauncher.feature.widgets.ui.WidgetResizeFrame
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h720dp-xhdpi")
internal class WidgetOptionsScreenshotTest(
    private val scene: OptionsScene,
    private val variant: ScreenshotVariant,
) {
    @get:Rule
    val composeRule = createComposeRule()

    private var hostView: View? = null

    @Test
    fun matchesGolden() {
        composeRule.setContent {
            val hostComposeView = LocalView.current
            SideEffect { hostView = hostComposeView }
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density.density, fontScale = variant.fontScale),
                LocalLayoutDirection provides variant.layoutDirection,
            ) {
                DastLauncherTheme(darkTheme = variant.darkTheme) {
                    Surface(
                        color = MaterialTheme.colorScheme.background,
                        modifier = Modifier.fillMaxWidth().testTag(SCREEN_TAG),
                    ) {
                        scene.Content()
                    }
                }
            }
        }
        awaitFirstFrame(
            waitForIdle = composeRule::waitForIdle,
            capture = { composeRule.onNodeWithTag(SCREEN_TAG).captureToImage().asAndroidBitmap() },
            redraw = { composeRule.runOnUiThread { hostView?.rootView?.invalidate() } },
        )
        composeRule.onNodeWithTag(SCREEN_TAG)
            .captureNodeImageWhenSettled(waitForIdle = composeRule::waitForIdle)
            .captureRoboImage(
                filePath = "src/test/screenshots/WidgetOptions${scene.name}_${variant.name}.png",
                roborazziOptions = screenshotOptions(),
            )
    }

    internal enum class OptionsScene(val label: String) {
        Full("Weather"),
        FixedHeight("Clock"),
        ResizeFrame("Weather"),
        StackEditor("Weather"),
    }

    @Composable
    private fun OptionsScene.Content() {
        when (this) {
            OptionsScene.Full -> WidgetOptionsContent(
                state = WidgetOptionsState(
                    uuid = "full",
                    label = label,
                    canResize = true,
                    canReconfigure = true,
                    canOpenSettings = true,
                    fullWidth = false,
                    canMoveUp = true,
                    canMoveDown = true,
                ),
                onEvent = {},
            )

            OptionsScene.FixedHeight -> WidgetOptionsContent(
                state = WidgetOptionsState(
                    uuid = "fixed",
                    label = label,
                    canResize = false,
                    canReconfigure = false,
                    canOpenSettings = false,
                    fullWidth = true,
                    fillsScreen = true,
                    canMoveUp = false,
                    canMoveDown = false,
                ),
                onEvent = {},
            )

            OptionsScene.StackEditor -> StackEditorContent(
                state = StackEditorState(
                    pages = listOf("Weather", "Agenda", "Notes").map(::named),
                    others = listOf(named("Battery")),
                ),
                infoFor = { null },
                onEvent = {},
            )

            OptionsScene.ResizeFrame -> Box(Modifier.padding(vertical = Sizes.MinTouchTarget)) {
                WidgetResizeFrame(
                    resizing = true,
                    heightDp = CURRENT_DP,
                    bounds = WidgetHeightBounds(minDp = MIN_DP, maxDp = MAX_DP),
                    onHeightChange = {},
                    onDone = {},
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(CURRENT_DP.dp)
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                    )
                }
            }
        }
    }

    private fun named(name: String) = placement(uuid = name).copy(savedLabel = name)

    private companion object {
        const val SCREEN_TAG = "screen"
        const val MIN_DP = 64
        const val MAX_DP = 240
        const val CURRENT_DP = 120

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} {1}")
        fun parameters(): List<Array<Any>> = OptionsScene.entries.flatMap { scene ->
            listOf(
                ScreenshotVariant.Light,
                ScreenshotVariant.Dark,
                ScreenshotVariant.FontScale200,
                ScreenshotVariant.Rtl,
            ).map { variant -> arrayOf(scene, variant) }
        }
    }
}
