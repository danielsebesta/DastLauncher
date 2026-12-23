package dev.sebesta.dastlauncher.feature.settings.whatsnew

import android.view.View
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
@Config(qualifiers = "w393dp-h852dp-xhdpi")
internal class WhatsNewScreenshotTest(
    private val notes: Notes,
    private val variant: ScreenshotVariant,
) {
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
                LocalDensity provides Density(density.density, fontScale = variant.fontScale),
                LocalLayoutDirection provides variant.layoutDirection,
            ) {
                DastLauncherTheme(
                    darkTheme = variant.darkTheme,
                    colorSource = ColorSource.Seed(
                        variant.seedColorArgb?.let { Color(it.toInt()) } ?: DefaultSeedColor,
                    ),
                    reducedMotion = true,
                ) {
                    Box(Modifier.testTag(SHEET_TAG)) {
                        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
                            WhatsNewContent(notes.state, onClose = {})
                        }
                    }
                }
            }
        }
        awaitFirstFrame(
            waitForIdle = composeRule::waitForIdle,
            capture = { composeRule.onNodeWithTag(SHEET_TAG).captureToImage().asAndroidBitmap() },
            redraw = { composeRule.runOnUiThread { hostView?.rootView?.invalidate() } },
        )
        composeRule.onNodeWithTag(SHEET_TAG).captureRoboImageWhenSettled(
            filePath = "src/test/screenshots/WhatsNew${notes.name}_${variant.name}.png",
            roborazziOptions = screenshotOptions(),
            waitForIdle = composeRule::waitForIdle,
        )
    }

    internal enum class Notes(val state: WhatsNewState) {
        Update(WhatsNewState("0.1.5", latest = ChangelogMarkdown.parse(LATEST))),
        Long(
            WhatsNewState(
                "0.1.7",
                latest = ChangelogMarkdown.parse(LATEST),
                earlier = ChangelogMarkdown.parse(LATEST + OLD),
            ),
        ),
        PlainText(WhatsNewState("0.1.4", latest = ChangelogMarkdown.parse(OLD))),
    }

    companion object {
        private const val SHEET_TAG = "sheet"

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} {1}")
        fun parameters(): List<Array<Any>> = Notes.entries.flatMap { notes ->
            listOf(
                ScreenshotVariant.Light,
                ScreenshotVariant.Dark,
                ScreenshotVariant.FontScale200,
                ScreenshotVariant.Rtl,
            ).map { variant -> arrayOf(notes, variant) }
        }
    }
}

private const val LATEST = """
## New
- **Setup guide** with live demos of the alphabet rail and the gestures.
- **What's new** after every update.

## Improved
- The alphabet rail opens in a round bow and follows your finger.

## Fixed
- Connected Bluetooth devices are found.
"""

private const val OLD = """
Reorder favorites in their own mode: open an app's sheet, choose Reorder favorites and drag.
A drag on Home now only scrolls or opens search.
"""
