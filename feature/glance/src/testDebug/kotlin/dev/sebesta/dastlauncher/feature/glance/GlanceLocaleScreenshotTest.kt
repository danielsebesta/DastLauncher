package dev.sebesta.dastlauncher.feature.glance

import android.content.Context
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
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.testing.ScreenshotLocale
import dev.sebesta.dastlauncher.core.testing.awaitFirstFrame
import dev.sebesta.dastlauncher.core.testing.captureRoboImageWhenSettled
import dev.sebesta.dastlauncher.core.testing.screenshotOptions
import dev.sebesta.dastlauncher.feature.glance.preview.GlancePreviewTheme
import dev.sebesta.dastlauncher.feature.glance.preview.GlancePreviewWallpaper
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.ZoneId
import java.time.ZonedDateTime

/**
 * Records the clock header with its time and date written by [GlanceTimeText] in the app's language (German and
 * Arabic, at 100 % and 200 % font scale) and the alarm line's real strings. In Arabic the header sits on the start
 * (right) edge while the digits of the time keep their order.
 *
 * Record with `./gradlew :feature:glance:recordRoborazziDebug`.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h400dp-xhdpi")
internal class GlanceLocaleScreenshotTest(private val locale: ScreenshotLocale) {
    @get:Rule
    val composeRule = createComposeRule()

    private var hostView: View? = null

    @Test
    fun matchesGolden() {
        RuntimeEnvironment.setQualifiers("+${locale.qualifiers}")
        val text = GlanceTimeText(ApplicationProvider.getApplicationContext<Context>())
        // A fixed moment in the device's own zone, which is the zone the header formats in: no wall clock is read,
        // and the recorded text is the same on any day.
        val now = ZonedDateTime.of(YEAR, MONTH, DAY, HOUR, MINUTE, 0, 0, ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
        val state = GlanceUiState(
            clock = text.clockText(now),
            date = text.dateText(now),
            slot = GlanceSlot.Alarm(time = text.clockText(now + ALARM_LATER_MS)),
        )
        composeRule.setContent {
            val hostComposeView = LocalView.current
            SideEffect { hostView = hostComposeView }
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density.density, fontScale = locale.fontScale),
                LocalLayoutDirection provides locale.layoutDirection,
            ) {
                GlancePreviewTheme(wallpaper = GlancePreviewWallpaper.Dark, darkTheme = true) {
                    Box(modifier = Modifier.fillMaxSize().testTag(HEADER_TAG)) {
                        GlanceHeader(state = state, onEvent = {}, modifier = Modifier.padding(Spacing.Large))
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
            filePath = "src/test/screenshots/GlanceLocale_Alarm_${locale.name}.png",
            roborazziOptions = screenshotOptions(),
            waitForIdle = composeRule::waitForIdle,
        )
    }

    companion object {
        private const val HEADER_TAG = "glance header"
        private const val YEAR = 2026
        private const val MONTH = 12
        private const val DAY = 12
        private const val HOUR = 14
        private const val MINUTE = 30
        private const val ALARM_LATER_MS = 17L * 60 * 60 * 1000

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun parameters(): List<Array<Any>> = ScreenshotLocale.entries.map { arrayOf(it) }
    }
}
