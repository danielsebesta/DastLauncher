package dev.sebesta.dastlauncher.feature.settings

import android.view.View
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.LauncherFont
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperHint
import dev.sebesta.dastlauncher.core.testing.ScreenshotVariant
import dev.sebesta.dastlauncher.core.testing.awaitFirstFrame
import dev.sebesta.dastlauncher.core.testing.captureRoboImageWhenSettled
import dev.sebesta.dastlauncher.core.testing.screenshotOptions
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewData
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Records the alternative bundled family (parity C7) where the choice is made and where the most text is: the Font
 * picker with its dialog open, and a text-heavy page, both drawn in Plus Jakarta Sans at the normal size and at
 * 200 % font scale.
 *
 * Record with `./gradlew :feature:settings:recordRoborazziDebug`; any other test run compares against the goldens in
 * `src/test/screenshots`.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xhdpi")
internal class PlusJakartaSansScreenshotTest(
    private val screen: Screen,
    private val variant: ScreenshotVariant,
) {
    @get:Rule
    val composeRule = createComposeRule()

    private var hostView: View? = null

    @Test
    fun matchesGolden() {
        // The picker dialog is a window of its own and takes its scale from the configuration, not from the
        // density the page below is composed with, so the scale is set where both windows read it.
        RuntimeEnvironment.setFontScale(variant.fontScale)
        composeRule.setContent {
            val hostComposeView = LocalView.current
            SideEffect { hostView = hostComposeView }
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density.density, fontScale = variant.fontScale),
            ) {
                DastLauncherTheme(
                    darkTheme = variant.darkTheme,
                    font = LauncherFont.PlusJakartaSans,
                    wallpaper = WallpaperHint.NoColors,
                    reducedMotion = false,
                ) {
                    Box(modifier = Modifier.fillMaxSize().testTag(SCREEN_TAG)) {
                        SettingsScreen(state = screen.state, onEvent = {}, modifier = Modifier.fillMaxSize())
                    }
                }
            }
        }
        val filePath = "src/test/screenshots/${screen.fileName}_PlusJakartaSans_${variant.name}.png"
        when (screen) {
            Screen.Picker -> {
                composeRule.onNodeWithText("Font").performScrollTo()
                composeRule.onNodeWithText("Font").performClick()
                composeRule.onNodeWithText("Plus Jakarta Sans").assertExists()
                // The dialog is a window of its own, so the picker golden is captured from its root.
                composeRule.onNode(isDialog()).captureRoboImageWhenSettled(
                    filePath = filePath,
                    roborazziOptions = screenshotOptions(),
                    waitForIdle = composeRule::waitForIdle,
                )
            }

            Screen.Privacy -> {
                awaitFirstFrame(
                    waitForIdle = composeRule::waitForIdle,
                    capture = { composeRule.onNodeWithTag(SCREEN_TAG).captureToImage().asAndroidBitmap() },
                    redraw = { composeRule.runOnUiThread { hostView?.rootView?.invalidate() } },
                )
                composeRule.onNodeWithTag(SCREEN_TAG).captureRoboImageWhenSettled(
                    filePath = filePath,
                    roborazziOptions = screenshotOptions(),
                    waitForIdle = composeRule::waitForIdle,
                )
            }
        }
    }

    internal enum class Screen(val state: SettingsUiState, val fileName: String) {
        Picker(SettingsPreviewData.appearance, "FontPicker"),
        Privacy(SettingsPreviewData.privacy, "Privacy"),
    }

    companion object {
        private const val SCREEN_TAG = "screen"

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} {1}")
        fun parameters(): List<Array<Any>> = Screen.entries.flatMap { screen ->
            listOf(ScreenshotVariant.Light, ScreenshotVariant.FontScale200).map { variant ->
                arrayOf(screen, variant)
            }
        }
    }
}
