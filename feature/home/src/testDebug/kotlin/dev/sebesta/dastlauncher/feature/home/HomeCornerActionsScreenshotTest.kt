package dev.sebesta.dastlauncher.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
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
import dev.sebesta.dastlauncher.feature.home.ui.CornerActionsButton
import dev.sebesta.dastlauncher.feature.home.ui.CornerActionsContent
import dev.sebesta.dastlauncher.feature.home.ui.HomeTokens
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Records the corner quick-action button over the wallpaper stand-in and its sheet body (parity X5).
 *
 * Record with `./gradlew :feature:home:recordRoborazziDebug --tests "*HomeCornerActionsScreenshotTest*"`.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h720dp-xhdpi")
internal class HomeCornerActionsScreenshotTest(
    private val scene: Scene,
    private val variant: ScreenshotVariant,
) {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun matchesGolden() {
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
                    reducedMotion = false,
                ) {
                    Box(modifier = Modifier.fillMaxSize().background(variant.wallpaperPaint).testTag(SCREEN_TAG)) {
                        when (scene) {
                            Scene.Button -> CornerActionsButton(
                                onClick = {},
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(
                                        horizontal = HomeTokens.ActionButtonSideMargin,
                                        vertical = HomeTokens.CornerActionBottomMargin,
                                    ),
                            )

                            Scene.Sheet -> CornerActionsContent(onEvent = {}, onDismiss = {})
                        }
                    }
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(SCREEN_TAG).captureRoboImageWhenSettled(
            filePath = "src/test/screenshots/HomeCornerActions_${scene.name}_${variant.name}.png",
            roborazziOptions = screenshotOptions(),
            waitForIdle = composeRule::waitForIdle,
        )
    }

    internal enum class Scene(val variants: List<ScreenshotVariant>) {
        Button(variants = listOf(ScreenshotVariant.Light, ScreenshotVariant.Dark)),
        Sheet(
            variants = listOf(
                ScreenshotVariant.Light,
                ScreenshotVariant.Dark,
                ScreenshotVariant.FontScale200,
            ),
        ),
    }

    companion object {
        private const val SCREEN_TAG = "screen"

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} {1}")
        fun parameters(): List<Array<Any>> = Scene.entries.flatMap { scene ->
            scene.variants.map { variant -> arrayOf(scene, variant) }
        }
    }
}
