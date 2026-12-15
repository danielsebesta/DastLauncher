package dev.sebesta.dastlauncher.feature.glance

import android.view.View
import androidx.compose.foundation.layout.Box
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
 * Records the header in every clock style, on its wallpaper, with a 24-hour clock in light, dark, 200 % font scale and
 * right to left, and with a 12-hour clock in light, where no style may show AM/PM. The header is as tall as its
 * content, so a style that overflowed its box would show in the golden rather than hide behind a fixed frame.
 *
 * Record with `./gradlew :feature:glance:recordRoborazziDebug`.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h1000dp-xhdpi")
internal class GlanceClockStyleScreenshotTest(
    private val style: GlanceClockStyle,
    private val clock: ClockText,
    private val variant: ScreenshotVariant,
) {
    @get:Rule
    val composeRule = createComposeRule()

    private var hostView: View? = null

    @Test
    fun matchesGolden() {
        val wallpaper = if (variant.darkTheme) GlancePreviewWallpaper.Dark else GlancePreviewWallpaper.Light
        composeRule.setContent {
            val hostComposeView = LocalView.current
            SideEffect { hostView = hostComposeView }
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density.density, fontScale = variant.fontScale),
                LocalLayoutDirection provides variant.layoutDirection,
            ) {
                GlancePreviewTheme(wallpaper = wallpaper, darkTheme = variant.darkTheme) {
                    Box(modifier = Modifier.testTag(TAG)) {
                        GlanceHeader(
                            state = GlancePreviewData.idle.copy(clock = clock.text, clockStyle = style),
                            onEvent = {},
                            modifier = Modifier.padding(Spacing.Large),
                        )
                    }
                }
            }
        }
        awaitFirstFrame(
            waitForIdle = composeRule::waitForIdle,
            capture = { composeRule.onNodeWithTag(TAG).captureToImage().asAndroidBitmap() },
            redraw = { composeRule.runOnUiThread { hostView?.rootView?.invalidate() } },
        )
        composeRule.onNodeWithTag(TAG).captureRoboImageWhenSettled(
            filePath = "src/test/screenshots/ClockStyle_${style.name}${clock.suffix}_${variant.name}.png",
            roborazziOptions = screenshotOptions(),
            waitForIdle = composeRule::waitForIdle,
        )
    }

    internal enum class ClockText(val text: String, val suffix: String) {
        TwentyFourHour("14:30", ""),
        TwelveHour("8:50 PM", "12Hour"),
    }

    companion object {
        private const val TAG = "clock style"

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} {1} {2}")
        fun parameters(): List<Array<Any>> = GlanceClockStyle.entries.flatMap { style ->
            val twentyFour = listOf(
                ScreenshotVariant.Light,
                ScreenshotVariant.Dark,
                ScreenshotVariant.FontScale200,
                ScreenshotVariant.Rtl,
            ).map { arrayOf<Any>(style, ClockText.TwentyFourHour, it) }
            twentyFour + listOf(arrayOf<Any>(style, ClockText.TwelveHour, ScreenshotVariant.Light))
        }
    }
}
