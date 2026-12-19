package dev.sebesta.dastlauncher.core.ui

import android.view.View
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import dev.sebesta.dastlauncher.core.designsystem.theme.ColorSource
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DefaultSeedColor
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperHint
import dev.sebesta.dastlauncher.core.testing.ScreenshotVariant
import dev.sebesta.dastlauncher.core.testing.awaitFirstFrame
import dev.sebesta.dastlauncher.core.testing.captureRoboImageWhenSettled
import dev.sebesta.dastlauncher.core.testing.screenshotOptions
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h1600dp-xhdpi")
internal class CardsScreenshotTest(private val case: Case) {
    @get:Rule
    val composeRule = createComposeRule()

    private var hostView: View? = null

    @Test
    fun matchesGolden() {
        val variant = case.variant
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
                    wallpaper = WallpaperHint.NoColors,
                    reducedMotion = false,
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth().testTag(CARD_TAG),
                        color = MaterialTheme.colorScheme.background,
                        contentColor = MaterialTheme.colorScheme.onBackground,
                    ) {
                        case.scene.render()
                    }
                }
            }
        }
        awaitFirstFrameBeforeCapture()
        if (case.scene == CardsScene.AppIconLoaded) {
            waitForLoadedIcons()
        }
        composeRule.onNodeWithTag(CARD_TAG).captureRoboImageWhenSettled(
            filePath = "src/test/screenshots/${case.scene.name}_${variant.name}.png",
            roborazziOptions = screenshotOptions(),
            waitForIdle = composeRule::waitForIdle,
        )
    }

    private fun awaitFirstFrameBeforeCapture() =
        awaitFirstFrame(
            waitForIdle = composeRule::waitForIdle,
            capture = { composeRule.onNodeWithTag(CARD_TAG).captureToImage().asAndroidBitmap() },
            redraw = { composeRule.runOnUiThread { hostView?.rootView?.invalidate() } },
        )

    private fun waitForLoadedIcons() {
        composeRule.waitUntil(timeoutMillis = LOAD_TIMEOUT_MILLIS) {
            val adaptive = composeRule.onNodeWithTag(LOADED_ICON_TAG).captureToImage().toPixelMap()
            val legacy = composeRule.onNodeWithTag(LOADED_LEGACY_TAG).captureToImage().toPixelMap()
            val adaptiveCentre = adaptive[adaptive.width / 2, adaptive.height / 2]
            val legacyCentre = legacy[legacy.width / 2, legacy.height / 2]
            val legacySpread = maxOf(legacyCentre.red, legacyCentre.green, legacyCentre.blue) -
                minOf(legacyCentre.red, legacyCentre.green, legacyCentre.blue)
            adaptiveCentre.red > WHITE_CHANNEL_MIN &&
                adaptiveCentre.green > WHITE_CHANNEL_MIN &&
                adaptiveCentre.blue > WHITE_CHANNEL_MIN &&
                legacySpread > LEGACY_COLOUR_SPREAD_MIN
        }
    }

    data class Case(val scene: CardsScene, val variant: ScreenshotVariant) {
        override fun toString() = "${scene.name}_${variant.name}"
    }

    companion object {
        private const val CARD_TAG = "card"
        private const val LOAD_TIMEOUT_MILLIS = 5_000L
        private const val WHITE_CHANNEL_MIN = 0.9f
        private const val LEGACY_COLOUR_SPREAD_MIN = 0.2f

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun parameters(): List<Array<Any>> = buildList {
            CardsScene.entries.filter { it != CardsScene.AppIconLoaded }.forEach { scene ->
                listOf(
                    ScreenshotVariant.Light,
                    ScreenshotVariant.Dark,
                    ScreenshotVariant.FontScale200,
                    ScreenshotVariant.Rtl,
                    ScreenshotVariant.DarkFontScale200,
                    ScreenshotVariant.SeedColour,
                ).forEach { variant -> add(arrayOf(Case(scene, variant))) }
            }
            listOf(
                ScreenshotVariant.Light,
                ScreenshotVariant.Dark,
                ScreenshotVariant.SeedColour,
            ).forEach { variant ->
                add(arrayOf(Case(CardsScene.AppIconLoaded, variant)))
            }
        }
    }
}
