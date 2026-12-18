package dev.sebesta.dastlauncher.feature.glance

import android.view.View
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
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
 * The dot matrix in the scenes its options make: plain, with seconds and the date in dots, dim with small dots,
 * and at a 200 % font on a narrow width, where the cells must shrink rather than clip. The plain style in light,
 * dark, 200 % and right to left is already recorded by [GlanceClockStyleScreenshotTest], which walks every style.
 *
 * The seconds scene pins the clock to keep its golden stable between runs.
 *
 * Record with `./gradlew :feature:glance:recordRoborazziDebug`.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h1000dp-xhdpi")
internal class DotMatrixScreenshotTest(private val scene: Scene) {
    @get:Rule
    val composeRule = createComposeRule()

    private var hostView: View? = null

    @Test
    fun matchesGolden() {
        composeRule.setContent {
            val hostComposeView = LocalView.current
            SideEffect { hostView = hostComposeView }
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density.density, fontScale = scene.fontScale),
            ) {
                GlancePreviewTheme(wallpaper = GlancePreviewWallpaper.Dark, darkTheme = true) {
                    Box(
                        modifier = Modifier.testTag(TAG).then(
                            scene.width?.let {
                                Modifier.width(it)
                            } ?: Modifier,
                        ),
                    ) {
                        GlanceHeader(
                            state = GlancePreviewData.idle.copy(
                                clock = "14:30",
                                clockStyle = GlanceClockStyle.DotMatrix,
                                dotMatrix = scene.options,
                                dateDots = if (scene.options.showDate) "17.12.2026" else "",
                            ),
                            onEvent = {},
                            modifier = Modifier.padding(Spacing.Large),
                            dotMatrixSecondOverride = FIXED_SECOND,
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
            filePath = "src/test/screenshots/DotMatrix_${scene.name}.png",
            roborazziOptions = screenshotOptions(),
            waitForIdle = composeRule::waitForIdle,
        )
    }

    internal enum class Scene(
        val options: DotMatrixClockOptions,
        val fontScale: Float = 1f,
        val width: androidx.compose.ui.unit.Dp? = null,
    ) {
        Plain(DotMatrixClockOptions()),
        SecondsAndDate(DotMatrixClockOptions(showSeconds = true, showDate = true)),
        DimSmallDots(DotMatrixClockOptions(brightnessPercent = 40, dotSizePercent = 45)),
        DoubleFontNarrow(
            DotMatrixClockOptions(showSeconds = true, showDate = true),
            fontScale = 2f,
            width = 240.dp,
        ),
    }

    companion object {
        private const val TAG = "dot matrix"
        private const val FIXED_SECOND = 19

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun parameters(): List<Array<Any>> = Scene.entries.map { arrayOf<Any>(it) }
    }
}
