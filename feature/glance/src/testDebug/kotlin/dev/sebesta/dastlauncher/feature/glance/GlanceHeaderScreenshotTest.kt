package dev.sebesta.dastlauncher.feature.glance

import android.view.View
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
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
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.testing.ScreenshotVariant
import dev.sebesta.dastlauncher.core.testing.awaitFirstFrame
import dev.sebesta.dastlauncher.core.testing.captureRoboImageWhenSettled
import dev.sebesta.dastlauncher.core.testing.screenshotOptions
import dev.sebesta.dastlauncher.feature.glance.preview.GlancePreviewData
import dev.sebesta.dastlauncher.feature.glance.preview.GlancePreviewTheme
import dev.sebesta.dastlauncher.feature.glance.preview.GlancePreviewWallpaper
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The stand-in wallpaper the shared variant is recorded on: busy for [ScreenshotVariant.LowContrast], dark for the
 * dark variants (including [ScreenshotVariant.DarkFontScale200], whose dark theme would otherwise fall through to
 * the light wallpaper).
 */
private val ScreenshotVariant.wallpaper: GlancePreviewWallpaper
    get() = when (this) {
        ScreenshotVariant.Dark, ScreenshotVariant.DarkFontScale200 -> GlancePreviewWallpaper.Dark
        ScreenshotVariant.LowContrast -> GlancePreviewWallpaper.Busy
        else -> GlancePreviewWallpaper.Light
    }

/**
 * Records the header on its wallpaper in light, dark, 200 % font scale, right to left, in dark at 200 % font scale,
 * and on a busy wallpaper. The header draws no box behind its text; on home the dim and the text shadow keep it
 * legible (design brief 1 and 5). [ScreenshotVariant.SeedColour] is not recorded: the header draws only
 * on-wallpaper roles, which the resolver derives from the wallpaper hint alone, so a seeded scheme renders
 * byte-identically to [ScreenshotVariant.Light].
 *
 * Record with `./gradlew :feature:glance:recordRoborazziDebug`; any other test run compares against the goldens in
 * `src/test/screenshots`.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h400dp-xhdpi")
internal class GlanceHeaderScreenshotTest(
    private val state: ScreenState,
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
                GlancePreviewTheme(wallpaper = variant.wallpaper, darkTheme = variant.darkTheme) {
                    Box(modifier = Modifier.fillMaxSize().testTag(HEADER_TAG)) {
                        GlanceHeader(state = state.state, onEvent = {}, modifier = Modifier.padding(Spacing.Large))
                    }
                }
            }
        }
        awaitFirstFrame(
            waitForIdle = composeRule::waitForIdle,
            capture = { composeRule.onNodeWithTag(HEADER_TAG).captureToImage().asAndroidBitmap() },
            redraw = { composeRule.runOnUiThread { hostView?.rootView?.invalidate() } },
        )
        composeRule.onNodeWithTag(HEADER_TAG).captureRoboImageWhenSettled(
            filePath = "src/test/screenshots/${state.name}_${variant.name}.png",
            roborazziOptions = screenshotOptions(),
            waitForIdle = composeRule::waitForIdle,
        )
    }

    internal enum class ScreenState(val state: GlanceUiState) {
        Idle(GlancePreviewData.idle),
        Alarm(GlancePreviewData.alarm),
        DoNotDisturb(GlancePreviewData.doNotDisturb),
        Charging(GlancePreviewData.charging),
        MediaShown(GlancePreviewData.mediaShown),
        MediaHidden(GlancePreviewData.mediaHidden),
        BoldTwoLine(GlancePreviewData.idle.copy(clockStyle = GlanceClockStyle.BoldTwoLine)),
        BoldTwoLine12Hour(
            GlancePreviewData.idle.copy(clock = "8:50 PM", clockStyle = GlanceClockStyle.BoldTwoLine),
        ),
    }

    companion object {
        private const val HEADER_TAG = "glance header"

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} {1}")
        fun parameters(): List<Array<Any>> = ScreenState.entries.flatMap { state ->
            val variants = when (state) {
                ScreenState.BoldTwoLine -> listOf(
                    ScreenshotVariant.Light,
                    ScreenshotVariant.Dark,
                    ScreenshotVariant.FontScale200,
                    ScreenshotVariant.Rtl,
                )

                ScreenState.BoldTwoLine12Hour -> listOf(ScreenshotVariant.Light, ScreenshotVariant.FontScale200)

                else -> listOf(
                    ScreenshotVariant.Light,
                    ScreenshotVariant.Dark,
                    ScreenshotVariant.FontScale200,
                    ScreenshotVariant.Rtl,
                    ScreenshotVariant.DarkFontScale200,
                    ScreenshotVariant.LowContrast,
                )
            }
            variants.map { variant -> arrayOf(state, variant) }
        }
    }
}
