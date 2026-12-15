package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.github.takahirom.roborazzi.captureRoboImage
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperHint
import dev.sebesta.dastlauncher.core.testing.screenshotOptions
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Records the Row popup on a landscape window: the card stays centred between equal margins, at most 360 dp wide,
 * and inside the window's height with its content scrolling.
 *
 * Record with `./gradlew :feature:apppopup:recordRoborazziDebug`.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h360dp-xhdpi")
internal class RowPopupLandscapeScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun matchesGolden() {
        composeRule.setContent {
            DastLauncherTheme(wallpaper = WallpaperHint.NoColors) {
                Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).testTag(SCREEN_TAG)) {
                    RowPopup(
                        state = RowPopupScene.Full.state.copy(
                            anchor = RowAnchor(left = 0, top = 220, right = 1280, bottom = 340),
                        ),
                        onEvent = {},
                        nowMillis = { NOW },
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(SCREEN_TAG).captureRoboImage(
            filePath = "src/test/screenshots/RowPopup_Full_Landscape.png",
            roborazziOptions = screenshotOptions(),
        )
    }

    private companion object {
        const val SCREEN_TAG = "screen"
    }
}
