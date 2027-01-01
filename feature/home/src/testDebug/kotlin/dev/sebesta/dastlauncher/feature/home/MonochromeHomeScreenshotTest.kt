package dev.sebesta.dastlauncher.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import dev.sebesta.dastlauncher.core.designsystem.theme.ColorSource
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DefaultSeedColor
import dev.sebesta.dastlauncher.core.testing.ScreenshotVariant
import dev.sebesta.dastlauncher.core.testing.captureRoboImageWhenSettled
import dev.sebesta.dastlauncher.core.testing.screenshotOptions
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h720dp-xhdpi")
internal class MonochromeHomeScreenshotTest(private val variant: ScreenshotVariant) {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun matchesGolden() {
        composeRule.setContent {
            DastLauncherTheme(
                darkTheme = variant.darkTheme,
                colorSource = ColorSource.Seed(DefaultSeedColor),
                wallpaper = variant.wallpaper,
                reducedMotion = false,
                monochrome = true,
            ) {
                Box(modifier = Modifier.fillMaxSize().background(variant.wallpaperPaint).testTag(SCREEN_TAG)) {
                    HomeScreen(
                        state = HomeUiState.Ready(
                            favouriteItems = PreviewData.favouriteItemsWithFolder,
                            sections = PreviewData.homeSections,
                        ),
                        onEvent = {},
                        header = { SampleGlanceHeader() },
                    )
                }
            }
        }
        composeRule.onNodeWithTag(SCREEN_TAG).captureRoboImageWhenSettled(
            filePath = "src/test/screenshots/MonochromeHome_${variant.name}.png",
            roborazziOptions = screenshotOptions(),
            waitForIdle = composeRule::waitForIdle,
        )
    }

    companion object {
        private const val SCREEN_TAG = "screen"

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun parameters(): List<Array<Any>> = listOf(ScreenshotVariant.Light, ScreenshotVariant.Dark).map { arrayOf(it) }
    }
}
