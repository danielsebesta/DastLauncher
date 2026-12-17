package dev.sebesta.dastlauncher.feature.search

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.github.takahirom.roborazzi.captureRoboImage
import dev.sebesta.dastlauncher.core.testing.ScreenshotVariant
import dev.sebesta.dastlauncher.core.testing.captureNodeImageWhenSettled
import dev.sebesta.dastlauncher.core.testing.screenshotOptions
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewTheme
import dev.sebesta.dastlauncher.feature.search.ui.SEARCH_OPTIONS_MENU_TAG
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Records the open search-field options menu in light and dark.
 *
 * Record with `./gradlew :feature:search:recordRoborazziDebug`.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xhdpi")
internal class SearchOptionsMenuScreenshotTest(
    private val variant: ScreenshotVariant,
) {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun matchesGolden() {
        composeRule.setContent {
            SearchPreviewTheme(darkTheme = variant.darkTheme) {
                SearchScreen(
                    state = SearchUiState(),
                    onEvent = {},
                    modifier = Modifier.fillMaxSize(),
                    imeVisible = false,
                )
            }
        }
        composeRule.onNodeWithContentDescription("Search options").performClick()
        // The menu lives in its own popup window, whose surface a screen capture can read mid-frame; the node
        // capture draws the view itself, so the golden does not depend on that swap, and the shared poll hands back
        // that same verified node image rather than a fresh window read.
        composeRule.onNodeWithTag(SEARCH_OPTIONS_MENU_TAG)
            .captureNodeImageWhenSettled(composeRule::waitForIdle)
            .captureRoboImage(
                filePath = "src/test/screenshots/SearchOptionsMenu_${variant.name}.png",
                roborazziOptions = screenshotOptions(),
            )
    }

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun parameters(): List<Array<Any>> = listOf(
            ScreenshotVariant.Light,
            ScreenshotVariant.Dark,
        ).map { arrayOf(it) }
    }
}
