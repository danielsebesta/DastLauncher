package dev.sebesta.dastlauncher.feature.home

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.unit.Density
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.ColorSource
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DefaultSeedColor
import dev.sebesta.dastlauncher.core.testing.ScreenshotVariant
import dev.sebesta.dastlauncher.core.testing.captureRoboImageWhenSettled
import dev.sebesta.dastlauncher.core.testing.screenshotOptions
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w700dp-h840dp-xhdpi")
internal class WideHomeScreenshotTest(
    private val screen: WideScreen,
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
                DastLauncherTheme(
                    darkTheme = variant.darkTheme,
                    colorSource = ColorSource.Seed(DefaultSeedColor),
                    wallpaper = variant.wallpaper,
                    reducedMotion = false,
                ) {
                    Box(Modifier.fillMaxSize().background(variant.wallpaperPaint).testTag(SCREEN_TAG)) {
                        HomeScreen(state = screen.state, onEvent = {}, header = { SampleGlanceHeader() })
                    }
                }
            }
        }
        screen.railEntry?.let(::jumpTo)
        composeRule.onNodeWithTag(SCREEN_TAG).captureRoboImageWhenSettled(
            filePath = "src/test/screenshots/WideHome_${screen.name}_${variant.name}.png",
            roborazziOptions = screenshotOptions(),
            waitForIdle = composeRule::waitForIdle,
        )
    }

    private fun jumpTo(entry: Float) {
        val rail = ApplicationProvider.getApplicationContext<Context>().getString(R.string.home_rail_name)
        composeRule.onNodeWithContentDescription(rail)
            .performSemanticsAction(SemanticsActions.SetProgress) { it(entry) }
        composeRule.waitForIdle()
    }

    internal enum class WideScreen(val state: HomeUiState.Ready, val railEntry: Float? = null) {
        AtRest(home()),
        ListOpen(home(), railEntry = 1f),
        Reordering(home().copy(editingFavourites = true)),
    }

    companion object {
        private const val SCREEN_TAG = "screen"

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} {1}")
        fun parameters(): List<Array<Any>> = WideScreen.entries.flatMap { screen ->
            listOf(
                ScreenshotVariant.Light,
                ScreenshotVariant.Dark,
                ScreenshotVariant.FontScale200,
                ScreenshotVariant.Rtl,
            ).map { variant -> arrayOf(screen, variant) }
        }
    }
}

private fun home() = HomeUiState.Ready(
    favouriteItems = PreviewData.favouriteItems,
    sections = PreviewData.homeSections,
)
