package dev.sebesta.dastlauncher.feature.apppopup

import android.view.View
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.asAndroidBitmap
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

/**
 * Records the Row popup over a plain page: the full popup in light, dark, 200 % font scale, right to left, in dark
 * at 200 % font scale, in a seeded colour scheme and with reduced motion; the popups without notifications
 * (shortcuts only, and nothing at all) in light, dark, 200 % font scale and right to left; the other states in
 * light.
 *
 * Record with `./gradlew :feature:apppopup:recordRoborazziDebug`; any other test run compares against the goldens in
 * `src/test/screenshots`.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xhdpi")
internal class RowPopupScreenshotTest(private val case: Case) {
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
                    reducedMotion = variant.reducedMotion,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                            .testTag(SCREEN_TAG),
                    ) {
                        RowPopup(
                            state = case.scene.state,
                            onEvent = {},
                            nowMillis = { NOW },
                            loadShortcutIcon = if (case.scene == RowPopupScene.ShortcutsOnly) {
                                { id: String, size: Int -> sampleIcon(id, size) }
                            } else {
                                null
                            },
                        )
                    }
                }
            }
        }
        awaitFirstFrame(
            waitForIdle = composeRule::waitForIdle,
            capture = { composeRule.onNodeWithTag(SCREEN_TAG).captureToImage().asAndroidBitmap() },
            redraw = { composeRule.runOnUiThread { hostView?.rootView?.invalidate() } },
        )
        composeRule.onNodeWithTag(SCREEN_TAG).captureRoboImageWhenSettled(
            filePath = "src/test/screenshots/RowPopup_${case.scene.name}_${variant.name}.png",
            roborazziOptions = screenshotOptions(),
            waitForIdle = composeRule::waitForIdle,
        )
    }

    /** A stand-in photo for the first shortcut; the second has none, so its letter shows. */
    private fun sampleIcon(shortcutId: String, sizePx: Int): ImageBitmap? {
        if (shortcutId != "navigate") return null
        val bitmap = ImageBitmap(sizePx, sizePx)
        val radius = sizePx / 2f
        Canvas(bitmap).drawCircle(Offset(radius, radius), radius, Paint().apply { color = Color(PHOTO_COLOUR) })
        return bitmap
    }

    data class Case(val scene: RowPopupScene, val variant: ScreenshotVariant) {
        override fun toString() = "${scene.name}_${variant.name}"
    }

    companion object {
        private const val SCREEN_TAG = "screen"
        private const val PHOTO_COLOUR = 0xFF2E7D6B

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun parameters(): List<Array<Any>> = buildList {
            listOf(
                ScreenshotVariant.Light,
                ScreenshotVariant.Dark,
                ScreenshotVariant.FontScale200,
                ScreenshotVariant.Rtl,
                ScreenshotVariant.DarkFontScale200,
                ScreenshotVariant.SeedColour,
                ScreenshotVariant.ReducedMotion,
            ).forEach { add(arrayOf(Case(RowPopupScene.Full, it))) }
            val quietScenes = listOf(RowPopupScene.ShortcutsOnly, RowPopupScene.Empty)
            quietScenes.forEach { scene ->
                listOf(
                    ScreenshotVariant.Light,
                    ScreenshotVariant.Dark,
                    ScreenshotVariant.FontScale200,
                    ScreenshotVariant.Rtl,
                ).forEach { add(arrayOf(Case(scene, it))) }
            }
            RowPopupScene.entries.filter { it != RowPopupScene.Full && it !in quietScenes }.forEach {
                add(arrayOf(Case(it, ScreenshotVariant.Light)))
            }
        }
    }
}
