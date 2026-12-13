package dev.sebesta.dastlauncher.core.designsystem.catalog

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import com.github.takahirom.roborazzi.captureRoboImage
import dev.sebesta.dastlauncher.core.designsystem.preview.PreviewTheme
import dev.sebesta.dastlauncher.core.testing.ScreenshotVariant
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

    @Test
    fun matchesGolden() {
        composeRule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density.density, fontScale = variant.fontScale),
                LocalLayoutDirection provides variant.layoutDirection,
            ) {
                PreviewTheme(darkTheme = variant.darkTheme) {
                    Surface {
                        Column(modifier = Modifier.fillMaxWidth().testTag(SPECIMEN_TAG)) { specimen.content() }
                    }
                }
            }
        }
        composeRule.onNodeWithTag(SPECIMEN_TAG).captureRoboImage(
            filePath = "src/test/screenshots/${specimen.name}_${variant.name}.png",
            roborazziOptions = screenshotOptions(),
        )
    }

    companion object {
        private const val SPECIMEN_TAG = "specimen"

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} {1}")
        fun parameters(): List<Array<Any>> = ComponentSpecimens.flatMap { specimen ->
            listOf(
                ScreenshotVariant.Light,
                ScreenshotVariant.Dark,
                ScreenshotVariant.FontScale200,
                ScreenshotVariant.Rtl,
            ).map { variant -> arrayOf(specimen, variant) }
        }
    }
}
