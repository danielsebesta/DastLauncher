package dev.sebesta.dastlauncher.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import dev.sebesta.dastlauncher.core.designsystem.theme.ColorSource
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DefaultSeedColor
import dev.sebesta.dastlauncher.core.testing.ScreenshotVariant
import dev.sebesta.dastlauncher.core.testing.captureRoboImageWhenSettled
import dev.sebesta.dastlauncher.core.testing.screenshotOptions
import dev.sebesta.dastlauncher.feature.home.ui.RailTeachHint
import dev.sebesta.dastlauncher.feature.home.ui.rememberRailPreviewState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Records the rail teach hint (parity O4): the finger mid-sweep and the reduced-motion text line.
 *
 * The finger scene freezes the test clock before composing and advances it a fixed span, so the golden
 * always shows the same frame of the loop; the static scene is the reduced-motion form, which never animates.
 *
 * Record with `./gradlew :feature:home:recordRoborazziDebug --tests "*RailTeachHintScreenshotTest*"`.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h720dp-xhdpi")
internal class RailTeachHintScreenshotTest(
    private val scene: Scene,
    private val variant: ScreenshotVariant,
) {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun matchesGolden() {
        if (scene == Scene.Finger) composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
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
                    wallpaper = variant.wallpaper,
                    reducedMotion = scene == Scene.Static || variant.reducedMotion,
                ) {
                    Box(modifier = Modifier.fillMaxSize().background(variant.wallpaperPaint).testTag(SCREEN_TAG)) {
                        val preview = rememberRailPreviewState()
                        RailTeachHint(layout = preview.layout, onFinish = {})
                    }
                }
            }
        }
        if (scene == Scene.Finger) {
            composeRule.waitForIdle()
            composeRule.mainClock.advanceTimeBy(FINGER_CAPTURE_MS)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(SCREEN_TAG).captureRoboImageWhenSettled(
            filePath = "src/test/screenshots/RailTeachHint_${scene.name}_${variant.name}.png",
            roborazziOptions = screenshotOptions(),
            waitForIdle = composeRule::waitForIdle,
        )
    }

    internal enum class Scene(val variants: List<ScreenshotVariant>) {
        Finger(variants = listOf(ScreenshotVariant.Light, ScreenshotVariant.Dark)),
        Static(variants = listOf(ScreenshotVariant.Light, ScreenshotVariant.Dark)),
    }

    companion object {
        private const val SCREEN_TAG = "screen"
        private const val FINGER_CAPTURE_MS = 500L

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} {1}")
        fun parameters(): List<Array<Any>> = Scene.entries.flatMap { scene ->
            scene.variants.map { variant -> arrayOf(scene, variant) }
        }
    }
}
