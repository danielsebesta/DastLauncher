package dev.sebesta.dastlauncher.feature.glance

import android.view.View
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import dev.sebesta.dastlauncher.core.designsystem.theme.ColorSource
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DefaultSeedColor
import dev.sebesta.dastlauncher.core.testing.ScreenshotVariant
import dev.sebesta.dastlauncher.core.testing.awaitFirstFrame
import dev.sebesta.dastlauncher.core.testing.captureRoboImageWhenSettled
import dev.sebesta.dastlauncher.core.testing.screenshotOptions
import dev.sebesta.dastlauncher.feature.glance.steps.StepsState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h720dp-xhdpi")
internal class GlanceHomeMenuScreenshotTest(
    private val scene: Scene,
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
                DastLauncherTheme(
                    darkTheme = variant.darkTheme,
                    pitchBlack = variant.pitchBlack,
                    colorSource = ColorSource.Seed(
                        variant.seedColorArgb?.let { Color(it.toInt()) } ?: DefaultSeedColor,
                    ),
                    reducedMotion = false,
                ) {
                    Surface(
                        modifier = Modifier.fillMaxSize().testTag(SCREEN_TAG),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                    ) {
                        GlanceHomeMenuContent(
                            state = scene.state,
                            onEvent = {},
                            host = GlanceHomeMenuHost(widgetPlaced = scene.widgetPlaced),
                            onDismiss = {},
                        )
                    }
                }
            }
        }
        awaitFirstFrame(
            waitForIdle = composeRule::waitForIdle,
            capture = { composeRule.onNodeWithTag(SCREEN_TAG).captureToImage().asAndroidBitmap() },
            redraw = { composeRule.runOnUiThread { hostView?.rootView?.invalidate() } },
        )
        composeRule.onNodeWithTag(SCREEN_TAG).captureRoboImageWhenSettled(
            filePath = "src/test/screenshots/HomeMenu_${scene.name}_${variant.name}.png",
            roborazziOptions = screenshotOptions(),
            waitForIdle = composeRule::waitForIdle,
        )
    }

    internal enum class Scene(val state: GlanceHomeMenuState, val widgetPlaced: Boolean) {
        AtRest(
            GlanceHomeMenuState(
                nextEvent = false,
                batteryPercentage = false,
                mediaControlsAvailable = false,
                mediaControlsHidden = false,
            ),
            widgetPlaced = false,
        ),
        WidgetAndMedia(
            GlanceHomeMenuState(
                nextEvent = true,
                batteryPercentage = true,
                mediaControlsAvailable = true,
                mediaControlsHidden = false,
            ),
            widgetPlaced = true,
        ),
        Steps(
            GlanceHomeMenuState(
                nextEvent = false,
                batteryPercentage = false,
                mediaControlsAvailable = false,
                mediaControlsHidden = false,
                steps = StepsState(available = true, on = true, count = 6_240),
            ),
            widgetPlaced = false,
        ),
    }

    companion object {
        private const val SCREEN_TAG = "screen"

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} {1}")
        fun parameters(): List<Array<Any>> = Scene.entries.flatMap { scene ->
            listOf(
                ScreenshotVariant.Light,
                ScreenshotVariant.Dark,
                ScreenshotVariant.FontScale200,
            ).map { arrayOf(scene, it) }
        }
    }
}
