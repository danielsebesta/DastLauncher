package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import com.github.takahirom.roborazzi.captureRoboImage
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperHint
import dev.sebesta.dastlauncher.core.testing.ScreenshotLocale
import dev.sebesta.dastlauncher.core.testing.screenshotOptions
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Records the full App sheet with the app's real German and Arabic strings, at 100 % and 200 % font scale: the action
 * grid and the option rows must wrap their long German labels, and Arabic mirrors the whole sheet.
 *
 * Record with `./gradlew :feature:apppopup:recordRoborazziDebug`.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xhdpi")
internal class AppSheetLocaleScreenshotTest(private val locale: ScreenshotLocale) {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun matchesGolden() {
        RuntimeEnvironment.setQualifiers("+${locale.qualifiers}")
        composeRule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density.density, fontScale = locale.fontScale),
                LocalLayoutDirection provides locale.layoutDirection,
            ) {
                DastLauncherTheme(darkTheme = false, wallpaper = WallpaperHint.NoColors, reducedMotion = false) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                            .testTag(SCREEN_TAG),
                    ) {
                        AppSheetScene.AppFull.render()
                    }
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(SCREEN_TAG).captureRoboImage(
            filePath = "src/test/screenshots/AppSheetLocale_AppFull_${locale.name}.png",
            roborazziOptions = screenshotOptions(),
        )
    }

    companion object {
        private const val SCREEN_TAG = "screen"

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun parameters(): List<Array<Any>> = ScreenshotLocale.entries.map { arrayOf(it) }
    }
}
