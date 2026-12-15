package dev.sebesta.dastlauncher.core.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.github.takahirom.roborazzi.captureRoboImage
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.ColorSource
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DefaultSeedColor
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperHint
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.testing.screenshotOptions
import dev.sebesta.dastlauncher.data.icons.PreviewAppIconLoader
import dev.sebesta.dastlauncher.data.icons.ProvideAppIconLoader
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import dev.sebesta.dastlauncher.data.icons.AppIcon as LoadedAppIcon

/**
 * The same adaptive preview icon with themed icons on and off: on, its monochrome oval is tinted in
 * `onSecondaryContainer` on a `secondaryContainer` plate; off, the colour icon is drawn as it is.
 *
 * Record with `./gradlew :core:ui:recordRoborazziDebug`; any other test run compares against the golden in
 * `src/test/screenshots`.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w360dp-h360dp-xhdpi")
internal class ThemedAppIconScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    private var plateColour = Color.Unspecified
    private var glyphColour = Color.Unspecified

    @Test
    fun theThemedGlyphIsTintedOnItsPlateAndTheColourIconIsNot() {
        composeRule.setContent {
            DastLauncherTheme(
                darkTheme = false,
                colorSource = ColorSource.Seed(DefaultSeedColor),
                wallpaper = WallpaperHint.NoColors,
                reducedMotion = false,
            ) {
                plateColour = MaterialTheme.colorScheme.secondaryContainer
                glyphColour = MaterialTheme.colorScheme.onSecondaryContainer
                Box(modifier = Modifier.fillMaxSize().testTag(SCENE_TAG)) {
                    Row(
                        modifier = Modifier.padding(Spacing.Large),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.Large),
                    ) {
                        ProvideAppIconLoader(PreviewAppIconLoader(LocalContext.current, themedOn = true)) {
                            LoadedAppIcon(
                                id = MapsId,
                                label = "Maps",
                                shape = AppIconShape.RoundedSquare,
                                modifier = Modifier.testTag(THEMED_ICON_TAG),
                            )
                        }
                        ProvideAppIconLoader(PreviewAppIconLoader(LocalContext.current, themedOn = false)) {
                            LoadedAppIcon(
                                id = MapsId,
                                label = "Maps",
                                shape = AppIconShape.RoundedSquare,
                                modifier = Modifier.testTag(COLOUR_ICON_TAG),
                            )
                        }
                    }
                }
            }
        }
        waitForThemedGlyph()
        assertThemedGlyphAndColourIcon()
        composeRule.onNodeWithTag(SCENE_TAG).captureRoboImage(
            filePath = "src/test/screenshots/ThemedAppIcon.png",
            roborazziOptions = screenshotOptions(),
        )
    }

    /** The preview loader answers on a background dispatcher, so the golden waits for the tinted glyph itself. */
    private fun waitForThemedGlyph() {
        composeRule.waitUntil(timeoutMillis = LOAD_TIMEOUT_MILLIS) {
            val themed = composeRule.onNodeWithTag(THEMED_ICON_TAG).captureToImage().toPixelMap()
            val centre = themed[themed.width / 2, themed.height / 2]
            val nearEdge = themed[themed.width / NEAR_EDGE_DIVISOR, themed.height / 2]
            centre.toArgb() == glyphColour.toArgb() && nearEdge.toArgb() == plateColour.toArgb()
        }
    }

    private fun assertThemedGlyphAndColourIcon() {
        val themed = composeRule.onNodeWithTag(THEMED_ICON_TAG).captureToImage().toPixelMap()
        assertEquals(glyphColour.toArgb(), themed[themed.width / 2, themed.height / 2].toArgb())
        assertEquals(plateColour.toArgb(), themed[themed.width / NEAR_EDGE_DIVISOR, themed.height / 2].toArgb())

        val colour = composeRule.onNodeWithTag(COLOUR_ICON_TAG).captureToImage().toPixelMap()
        val colourCentre = colour[colour.width / 2, colour.height / 2]
        assertEquals(1f, colourCentre.red, CHANNEL_TOLERANCE)
        assertEquals(1f, colourCentre.green, CHANNEL_TOLERANCE)
        assertEquals(1f, colourCentre.blue, CHANNEL_TOLERANCE)
    }

    private companion object {
        const val SCENE_TAG = "themed and colour icons"
        const val THEMED_ICON_TAG = "themed icon"
        const val COLOUR_ICON_TAG = "colour icon"
        const val LOAD_TIMEOUT_MILLIS = 5_000L

        // One tenth of the icon's width: inside the glyph's plate, outside the shrunk glyph.
        const val NEAR_EDGE_DIVISOR = 10
        const val CHANNEL_TOLERANCE = 0.01f
        val MapsId = AppEntryId("preview.maps", "Main", profileSerial = 0)
    }
}
