package dev.sebesta.dastlauncher.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.theme.ColorSource
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DefaultSeedColor
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.testing.ScreenshotVariant
import dev.sebesta.dastlauncher.core.testing.captureRoboImageWhenSettled
import dev.sebesta.dastlauncher.core.testing.screenshotOptions
import dev.sebesta.dastlauncher.core.ui.LocalWidgetColumnPadding
import dev.sebesta.dastlauncher.core.ui.WidgetSlotState
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h720dp-xhdpi")
internal class HomeWidgetScreenshotTest(private val variant: ScreenshotVariant) {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun matchesGolden() = capture("FullWidth") { slot -> SampleWidget(slot, "Full-width home widget") }

    @Test
    fun aWidgetWithMarginsEndsBeforeTheRail() = capture("Margins") { slot ->
        SampleWidget(slot, "Home widget", Modifier.padding(LocalWidgetColumnPadding.current))
    }

    private fun capture(name: String, widget: @Composable (WidgetSlotState) -> Unit) {
        val state = HomeUiState.Ready(
            favouriteItems = PreviewData.favouriteItems.take(VISIBLE_FAVOURITES),
            sections = PreviewData.homeSections,
            preferences = HomePreferences(showAlphabetOnHome = true),
        )
        composeRule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density.density, fontScale = variant.fontScale),
                LocalLayoutDirection provides variant.layoutDirection,
            ) {
                DastLauncherTheme(
                    darkTheme = variant.darkTheme,
                    pitchBlack = variant.pitchBlack,
                    colorSource = ColorSource.Seed(
                        variant.seedColorArgb?.let { Color(it.toInt()) } ?: DefaultSeedColor,
                    ),
                    wallpaper = variant.wallpaper,
                    reducedMotion = false,
                ) {
                    Box(modifier = Modifier.fillMaxSize().background(variant.wallpaperPaint).testTag(SCREEN_TAG)) {
                        HomeScreen(
                            state = state,
                            onEvent = {},
                            header = { SampleGlanceHeader() },
                            widget = widget,
                        )
                    }
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(SCREEN_TAG).captureRoboImageWhenSettled(
            filePath = "src/test/screenshots/HomeWidget_${name}_${variant.name}.png",
            roborazziOptions = screenshotOptions(),
            waitForIdle = composeRule::waitForIdle,
        )
    }

    @Composable
    private fun SampleWidget(slot: WidgetSlotState, text: String, modifier: Modifier = Modifier) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = MaterialTheme.shapes.large,
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = Spacing.Small)
                .border(Sizes.Stroke, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.large)
                .onGloballyPositioned { slot.bounds = it.boundsInWindow() },
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = WIDGET_HEIGHT)
                    .padding(Spacing.Large),
            ) {
                Text(text = "Weather forecast", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }

    companion object {
        private const val SCREEN_TAG = "screen"
        private const val VISIBLE_FAVOURITES = 3
        private val WIDGET_HEIGHT = 96.dp

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun parameters(): List<Array<Any>> = listOf(
            ScreenshotVariant.Light,
            ScreenshotVariant.Dark,
            ScreenshotVariant.FontScale200,
            ScreenshotVariant.Rtl,
        ).map { arrayOf(it) }
    }
}
