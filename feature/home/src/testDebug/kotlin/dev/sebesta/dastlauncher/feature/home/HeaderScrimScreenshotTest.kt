@file:Suppress("MagicNumber") // Stand-in wallpaper colours and header geometry, not tokens.

package dev.sebesta.dastlauncher.feature.home

import android.view.View
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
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
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.theme.ColorSource
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DefaultSeedColor
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperDim
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperHint
import dev.sebesta.dastlauncher.core.testing.ScreenshotVariant
import dev.sebesta.dastlauncher.core.testing.awaitFirstFrame
import dev.sebesta.dastlauncher.core.testing.captureRoboImageWhenSettled
import dev.sebesta.dastlauncher.core.testing.screenshotOptions
import dev.sebesta.dastlauncher.feature.home.ui.HeaderScrim
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Records the glance header's scrim over a stand-in for the emulator's stock wallpaper: a light cloud at the top over a
 * navy ground, which reports only its navy and a muted blue. White header text measured 2.70:1 on the cloud before.
 *
 * Record with `./gradlew :feature:home:recordRoborazziDebug`; any other test run compares against the goldens in
 * `src/test/screenshots`.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h720dp-xhdpi")
internal class HeaderScrimScreenshotTest(private val variant: ScreenshotVariant) {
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
                    colorSource = ColorSource.Seed(
                        variant.seedColorArgb?.let { Color(it.toInt()) } ?: DefaultSeedColor,
                    ),
                    wallpaper = StockHint,
                    reducedMotion = false,
                ) {
                    Box(Modifier.fillMaxSize().background(StockPaint).testTag(SCREEN_TAG)) {
                        WallpaperDim(dim = USER_DIM) {
                            HeaderScrim(bottom = { HEADER_BOTTOM }, fade = HEADER_FADE, shift = { 0f }, alpha = { 1f })
                            HeaderText()
                        }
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
            filePath = "src/test/screenshots/HeaderScrim_${variant.name}.png",
            roborazziOptions = screenshotOptions(),
            waitForIdle = composeRule::waitForIdle,
        )
    }

    companion object {
        private const val SCREEN_TAG = "screen"
        private const val USER_DIM = 0.25f

        // In pixels at xhdpi: the header's lower edge and the fade under it, about as home places them.
        private const val HEADER_BOTTOM = 330f
        private const val HEADER_FADE = 112f

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun parameters(): List<Array<Any>> = listOf(ScreenshotVariant.Light, ScreenshotVariant.Dark)
            .map { arrayOf(it) }
    }
}

private val StockHint = WallpaperHint(listOf(Color(0xFF10101C), Color(0xFF8A95B0)), supportsDarkText = false)

private val StockPaint = Brush.verticalGradient(
    0f to Color(0xFFDDE1EC),
    0.3f to Color(0xFFB4C4EA),
    0.45f to Color(0xFF10101C),
)

@Composable
private fun HeaderText() {
    val colors = DastTheme.onWallpaperColors
    Column(Modifier.padding(start = 24.dp, top = 56.dp)) {
        Text("14:30", color = colors.onWallpaper, style = colors.shadowed(MaterialTheme.typography.displayLarge))
        Text(
            "Wed, Dec 16",
            color = colors.onWallpaperVariant,
            style = colors.shadowed(MaterialTheme.typography.bodyLarge),
        )
    }
}
