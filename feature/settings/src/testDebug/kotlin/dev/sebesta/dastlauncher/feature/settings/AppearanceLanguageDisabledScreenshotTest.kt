package dev.sebesta.dastlauncher.feature.settings

import android.view.View
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperHint
import dev.sebesta.dastlauncher.core.testing.awaitFirstFrame
import dev.sebesta.dastlauncher.core.testing.captureRoboImageWhenSettled
import dev.sebesta.dastlauncher.core.testing.screenshotOptions
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewData
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [32], qualifiers = "w360dp-h640dp-xhdpi")
internal class AppearanceLanguageDisabledScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    private var hostView: View? = null

    @Test
    fun showsSystemLanguageWhenPerAppLanguageIsUnsupported() {
        RuntimeEnvironment.setQualifiers("+en")
        composeRule.setContent {
            val hostComposeView = LocalView.current
            SideEffect { hostView = hostComposeView }
            DastLauncherTheme(darkTheme = false, wallpaper = WallpaperHint.NoColors, reducedMotion = false) {
                Box(modifier = Modifier.fillMaxSize().testTag(SCREEN_TAG)) {
                    SettingsScreen(
                        state = SettingsPreviewData.appearance,
                        onEvent = {},
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
        composeRule.onNodeWithText("Language").performScrollTo().assertIsNotEnabled()
        awaitFirstFrame(
            waitForIdle = composeRule::waitForIdle,
            capture = { composeRule.onNodeWithTag(SCREEN_TAG).captureToImage().asAndroidBitmap() },
            redraw = { composeRule.runOnUiThread { hostView?.rootView?.invalidate() } },
        )
        composeRule.onNodeWithTag(SCREEN_TAG).captureRoboImageWhenSettled(
            filePath = "src/test/screenshots/Appearance_LanguageDisabled_Api32.png",
            roborazziOptions = screenshotOptions(),
            waitForIdle = composeRule::waitForIdle,
        )
    }

    private companion object {
        const val SCREEN_TAG = "screen"
    }
}
