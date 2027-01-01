package dev.sebesta.dastlauncher.core.ui

import android.view.View
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.ColorSource
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DefaultSeedColor
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperHint
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.testing.awaitFirstFrame
import dev.sebesta.dastlauncher.core.testing.captureRoboImageWhenSettled
import dev.sebesta.dastlauncher.core.testing.screenshotOptions
import dev.sebesta.dastlauncher.data.icons.PreviewAppIconLoader
import dev.sebesta.dastlauncher.data.icons.ProvideAppIconLoader
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import dev.sebesta.dastlauncher.data.icons.AppIcon as LoadedAppIcon

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w360dp-h360dp-xhdpi")
internal class ThemedAppIconScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    private var plateColour = Color.Unspecified
    private var glyphColour = Color.Unspecified
    private var hostView: View? = null

    @Test
    fun theThemedGlyphIsTintedOnItsPlate() = matchesGolden("ThemedAppIcon", monochrome = false)

    @Test
    fun theMonochromeLookDropsThePlateAndTakesTheTextColor() =
        matchesGolden("ThemedAppIconMonochrome", monochrome = true)

    private fun matchesGolden(name: String, monochrome: Boolean) {
        composeRule.setContent {
            val hostComposeView = LocalView.current
            SideEffect { hostView = hostComposeView }
            DastLauncherTheme(
                darkTheme = false,
                colorSource = ColorSource.Seed(DefaultSeedColor),
                wallpaper = WallpaperHint.NoColors,
                reducedMotion = false,
                monochrome = monochrome,
            ) {
                val scheme = MaterialTheme.colorScheme
                plateColour = if (monochrome) scheme.surface else scheme.secondaryContainer
                glyphColour = if (monochrome) scheme.onSurface else scheme.onSecondaryContainer
                Surface(modifier = Modifier.fillMaxSize().testTag(SCENE_TAG)) {
                    Row(
                        modifier = Modifier.padding(Spacing.Large),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.Large),
                    ) {
                        ProvideAppIconLoader(
                            PreviewAppIconLoader(LocalContext.current, dispatcher = Dispatchers.Unconfined),
                        ) {
                            LoadedAppIcon(
                                id = MapsId,
                                label = "Maps",
                                shape = AppIconShape.RoundedSquare,
                                modifier = Modifier.testTag(THEMED_ICON_TAG),
                            )
                        }
                    }
                }
            }
        }
        awaitFirstFrame(
            waitForIdle = composeRule::waitForIdle,
            capture = { composeRule.onNodeWithTag(SCENE_TAG).captureToImage().asAndroidBitmap() },
            redraw = { composeRule.runOnUiThread { hostView?.rootView?.invalidate() } },
        )
        waitForThemedGlyph()
        assertThemedGlyph()
        composeRule.onNodeWithTag(SCENE_TAG).captureRoboImageWhenSettled(
            filePath = "src/test/screenshots/$name.png",
            roborazziOptions = screenshotOptions(),
            waitForIdle = composeRule::waitForIdle,
        )
    }

    private fun waitForThemedGlyph() {
        composeRule.waitUntil(timeoutMillis = LOAD_TIMEOUT_MILLIS) {
            val themed = composeRule.onNodeWithTag(THEMED_ICON_TAG).captureToImage().toPixelMap()
            val centre = themed[themed.width / 2, themed.height / 2]
            val nearEdge = themed[themed.width / NEAR_EDGE_DIVISOR, themed.height / 2]
            centre.toArgb() == glyphColour.toArgb() && nearEdge.toArgb() == plateColour.toArgb()
        }
    }

    private fun assertThemedGlyph() {
        val themed = composeRule.onNodeWithTag(THEMED_ICON_TAG).captureToImage().toPixelMap()
        assertEquals(glyphColour.toArgb(), themed[themed.width / 2, themed.height / 2].toArgb())
        assertEquals(plateColour.toArgb(), themed[themed.width / NEAR_EDGE_DIVISOR, themed.height / 2].toArgb())
    }

    private companion object {
        const val SCENE_TAG = "themed icon scene"
        const val THEMED_ICON_TAG = "themed icon"
        const val LOAD_TIMEOUT_MILLIS = 5_000L

        const val NEAR_EDGE_DIVISOR = 10
        val MapsId = AppEntryId("preview.maps", "Main", profileSerial = 0)
    }
}
