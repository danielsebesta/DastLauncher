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
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.core.testing.ScreenshotLocale
import dev.sebesta.dastlauncher.core.testing.ScreenshotVariant
import dev.sebesta.dastlauncher.core.testing.captureRoboImageWhenSettled
import dev.sebesta.dastlauncher.core.testing.screenshotOptions
import dev.sebesta.dastlauncher.feature.glance.GlanceHeader
import dev.sebesta.dastlauncher.feature.glance.GlanceUiState
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import dev.sebesta.dastlauncher.feature.home.data.toHomeSections
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Records home with the app's real German and Arabic strings, at 100 % and 200 % font scale: at rest, with the
 * suggestions' heading and a long app name, and with the A–Z list open. In Arabic the rows read from the right (icon
 * on the right, label right-aligned) while the rail stays on the physical thumb side the setting names, and the
 * sections carry Arabic initials before the Latin ones (home and rail spec rule 6).
 *
 * Record with `./gradlew :feature:home:recordRoborazziDebug`.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h720dp-xhdpi")
internal class HomeLocaleScreenshotTest(
    private val scene: Scene,
    private val locale: ScreenshotLocale,
) {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun matchesGolden() {
        RuntimeEnvironment.setQualifiers("+${locale.qualifiers}")
        val rtl = locale.layoutDirection == LayoutDirection.Rtl
        composeRule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density.density, fontScale = locale.fontScale),
                LocalLayoutDirection provides locale.layoutDirection,
            ) {
                DastLauncherTheme(
                    darkTheme = true,
                    wallpaper = ScreenshotVariant.Dark.wallpaper,
                    reducedMotion = false,
                ) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .background(ScreenshotVariant.Dark.wallpaperPaint)
                            .testTag(SCREEN_TAG),
                    ) {
                        HomeScreen(
                            state = state(rtl),
                            onEvent = {},
                            header = {
                                GlanceHeader(
                                    if (rtl) {
                                        GlanceUiState(clock = "٢:٣٠ م", date = "السبت، ١٢ ديسمبر")
                                    } else {
                                        GlanceUiState(clock = "14:30", date = "Sa., 12. Dez.")
                                    },
                                    onEvent = {},
                                )
                            },
                        )
                    }
                }
            }
        }
        if (scene == Scene.ListOpen) {
            val rail = ApplicationProvider.getApplicationContext<Context>().getString(R.string.home_rail_name)
            composeRule.onNodeWithContentDescription(rail).performSemanticsAction(SemanticsActions.SetProgress) {
                it(1f)
            }
            composeRule.waitForIdle()
        }
        composeRule.onNodeWithTag(SCREEN_TAG).captureRoboImageWhenSettled(
            filePath = "src/test/screenshots/HomeLocale_${scene.name}_${locale.name}.png",
            roborazziOptions = screenshotOptions(),
            waitForIdle = composeRule::waitForIdle,
        )
    }

    internal enum class Scene { AtRest, ListOpen }

    companion object {
        private const val SCREEN_TAG = "screen"

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} {1}")
        fun parameters(): List<Array<Any>> = Scene.entries.flatMap { scene ->
            ScreenshotLocale.entries.map { locale -> arrayOf(scene, locale) }
        }
    }
}

private val LongNamedApp = PreviewData.entry("Fahrplanauskunft Verkehrsverbund Rhein-Neckar", "F")

private val ArabicSections = listOf(
    "ا" to listOf("الهاتف", "الرسائل", "الكاميرا"),
    "ج" to listOf("جهات الاتصال"),
    "ص" to listOf("صور"),
    "C" to listOf("Chrome", "Calendar"),
    "M" to listOf("Maps"),
).map { (letter, labels) -> AppSection(letter, labels.map { PreviewData.entry(it, letter) }) }

private fun state(rtl: Boolean): HomeUiState.Ready = if (rtl) {
    val apps = ArabicSections.flatMap { it.entries }
    HomeUiState.Ready(
        favouriteItems = apps.filter { it.label in setOf("الهاتف", "الرسائل", "الكاميرا", "Chrome") }
            .map(HomeFavourite::App),
        sections = ArabicSections.toHomeSections(),
        suggestedApps = apps.filter { it.label == "صور" },
        workApps = WorkApps(isPaused = false, canPause = true),
        preferences = HomePreferences(thumbSide = ThumbSide.Right),
    )
} else {
    HomeUiState.Ready(
        favouriteItems = PreviewData.favouriteItemsWithFolder.take(3) + HomeFavourite.App(LongNamedApp),
        sections = PreviewData.homeSections,
        suggestedApps = PreviewData.suggestedApps.take(1),
        workApps = WorkApps(isPaused = false, canPause = true),
        preferences = HomePreferences(thumbSide = ThumbSide.Right),
    )
}
