package dev.sebesta.dastlauncher.core.designsystem.catalog

import android.view.View
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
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
import dev.sebesta.dastlauncher.core.designsystem.preview.PreviewTheme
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

/**
 * Records every catalogue specimen in light, dark, 200 % font scale and right to left.
 *
 * The pilot specimens below are additionally recorded in dark at 200 % font scale and in a seeded
 * scheme from a different seed colour, to prove those shared variants before the rollout reaches every specimen.
 *
 * Record with `./gradlew :core:designsystem:recordRoborazziDebug`; any other test run compares against the
 * goldens in `src/test/screenshots`.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h1600dp-xhdpi")
internal class ComponentScreenshotTest(
    private val specimen: ComponentSpecimen,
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
                PreviewTheme(
                    darkTheme = variant.darkTheme,
                    seedColor = variant.seedColorArgb?.let { Color(it.toInt()) } ?: DefaultSeedColor,
                ) {
                    Surface {
                        Column(modifier = Modifier.fillMaxWidth().testTag(SPECIMEN_TAG)) { specimen.content() }
                    }
                }
            }
        }
        awaitFirstFrame(
            waitForIdle = composeRule::waitForIdle,
            capture = { composeRule.onNodeWithTag(SPECIMEN_TAG).captureToImage().asAndroidBitmap() },
            redraw = { composeRule.runOnUiThread { hostView?.rootView?.invalidate() } },
        )
        composeRule.onNodeWithTag(SPECIMEN_TAG).captureRoboImageWhenSettled(
            filePath = "src/test/screenshots/${specimen.name}_${variant.name}.png",
            roborazziOptions = screenshotOptions(),
            waitForIdle = composeRule::waitForIdle,
        )
    }

    companion object {
        private const val SPECIMEN_TAG = "specimen"

        /**
         * Text-bearing specimens chosen for the variant-expansion pilot: a row on the wallpaper, a heading on
         * both backdrops, an empty state with a message and an action, and a banner with buttons. Together they
         * cover wrapping at 200 % in the dark and a visible seed shift on surfaces and primary actions.
         */
        private val PILOT_SPECIMENS = setOf("AppRow", "SectionHeader", "EmptyState", "InlineBanner")

        private val BASE_VARIANTS = listOf(
            ScreenshotVariant.Light,
            ScreenshotVariant.Dark,
            ScreenshotVariant.FontScale200,
            ScreenshotVariant.Rtl,
        )

        private val PILOT_EXTRA_VARIANTS = listOf(
            ScreenshotVariant.DarkFontScale200,
            ScreenshotVariant.SeedColour,
        )

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} {1}")
        fun parameters(): List<Array<Any>> = ComponentSpecimens.flatMap { specimen ->
            val variants =
                if (specimen.name in PILOT_SPECIMENS) BASE_VARIANTS + PILOT_EXTRA_VARIANTS else BASE_VARIANTS
            variants.map { variant -> arrayOf(specimen, variant) }
        }
    }
}
