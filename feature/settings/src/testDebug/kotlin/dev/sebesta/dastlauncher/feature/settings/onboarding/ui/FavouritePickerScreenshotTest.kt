package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import android.view.View
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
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
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperHint
import dev.sebesta.dastlauncher.core.model.AppEntryId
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
 * Records the favourites picker of a first run with two suggestions ticked, narrowed by a search and matching
 * nothing, in light, dark, 200 % font scale and right to left, in dark at 200 % font scale and in a seeded colour
 * scheme.
 *
 * Record with `./gradlew :feature:settings:recordRoborazziDebug`; any other test run compares against the goldens in
 * `src/test/screenshots`.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xhdpi")
internal class FavouritePickerScreenshotTest(
    private val state: ScreenState,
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
                    wallpaper = WallpaperHint.NoColors,
                    reducedMotion = false,
                ) {
                    Box(modifier = Modifier.fillMaxSize().testTag(SCREEN_TAG)) {
                        FavouritePickerScreen(state = state.state, onEvent = {}, modifier = Modifier.fillMaxSize())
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
            filePath = "src/test/screenshots/FavouritePicker${state.suffix}_${variant.name}.png",
            roborazziOptions = screenshotOptions(),
            waitForIdle = composeRule::waitForIdle,
        )
    }

    internal enum class ScreenState(val state: FavouritePickerState, val suffix: String) {
        Suggested(suggested(), ""),
        SearchNarrowed(
            suggested().copy(
                query = "ar",
                suggestions = emptyList(),
                sections = suggested().sections.mapNotNull { section ->
                    val rows = section.rows.filter { it.label.contains("ar") }
                    if (rows.isEmpty()) null else section.copy(rows = rows)
                },
            ),
            "Search",
        ),
        NoMatch(suggested().copy(query = "zz", suggestions = emptyList(), sections = emptyList()), "NoMatch"),
    }

    companion object {
        private const val SCREEN_TAG = "screen"

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} {1}")
        fun parameters(): List<Array<Any>> = ScreenState.entries.flatMap { screen ->
            listOf(
                ScreenshotVariant.Light,
                ScreenshotVariant.Dark,
                ScreenshotVariant.FontScale200,
                ScreenshotVariant.Rtl,
                ScreenshotVariant.DarkFontScale200,
                ScreenshotVariant.SeedColour,
            ).map { variant -> arrayOf(screen, variant) }
        }

        private fun suggested() = FavouritePickerState(
            suggestions = listOf(
                row("messaging", "Messages", isSelected = true),
                row("dialer", "Phone", isSelected = true),
            ),
            sections = listOf(
                FavouritePickerSection("C", listOf(row("camera", "Camera", isSelected = false))),
                FavouritePickerSection(
                    "M",
                    listOf(
                        row("maps", "Maps", isSelected = false),
                        row("messaging", "Messages", isSelected = true),
                    ),
                ),
                FavouritePickerSection("P", listOf(row("dialer", "Phone", isSelected = true))),
            ),
            selectedCount = 2,
            isLoading = false,
        )

        private fun row(packageName: String, label: String, isSelected: Boolean) = FavouritePickerRow(
            id = AppEntryId(
                packageName = "com.example.$packageName",
                activityName = "com.example.$packageName.Main",
                profileSerial = 0,
            ),
            label = label,
            isSelected = isSelected,
        )
    }
}
