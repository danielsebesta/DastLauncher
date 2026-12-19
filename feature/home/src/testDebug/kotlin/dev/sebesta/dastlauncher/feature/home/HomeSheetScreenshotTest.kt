package dev.sebesta.dastlauncher.feature.home

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import dev.sebesta.dastlauncher.core.designsystem.theme.ColorSource
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DefaultSeedColor
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.testing.ScreenshotVariant
import dev.sebesta.dastlauncher.core.testing.captureRoboImageWhenSettled
import dev.sebesta.dastlauncher.core.testing.screenshotOptions
import dev.sebesta.dastlauncher.feature.apppopup.FolderMember
import dev.sebesta.dastlauncher.feature.apppopup.FolderSheetContent
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import dev.sebesta.dastlauncher.feature.home.ui.HomeAppSheet
import dev.sebesta.dastlauncher.feature.home.ui.HomeFolderSheet
import dev.sebesta.dastlauncher.feature.home.ui.PausedWorkDialog
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.util.Locale

/**
 * Records the sheets and dialog home hosts over the home column on its wallpaper: the paused work prompt, the
 * folder sheet opened by a folder row and the app sheet opened by a long press, in light, dark, pure black,
 * 200 % font scale and right to left, in dark at 200 % font scale and in a seeded colour scheme.
 *
 * The Rtl variant hosts the sheet alone (without [HomeContent]): home forces LTR for the physical thumb edge, and
 * under Robolectric that also makes ModalBottomSheet's dialog window LTR. Recording the sheet with an explicit Rtl
 * configuration verifies mirroring of the overlays themselves.
 *
 * Record with `./gradlew :feature:home:recordRoborazziDebug`; any other test run compares against the goldens in
 * `src/test/screenshots`.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h720dp-xhdpi")
internal class HomeSheetScreenshotTest(
    private val scene: Scene,
    private val variant: ScreenshotVariant,
) {
    @get:Rule
    val composeRule = createComposeRule()

    @Before
    fun applyLayoutDirectionQualifiers() {
        if (variant.layoutDirection == LayoutDirection.Rtl) {
            RuntimeEnvironment.setQualifiers("+ldrtl")
        }
    }

    @Test
    fun matchesGolden() {
        composeRule.setContent {
            val density = LocalDensity.current
            val configuration = Configuration(LocalConfiguration.current).apply {
                if (variant.layoutDirection == LayoutDirection.Rtl) {
                    setLayoutDirection(Locale("ar"))
                }
            }
            CompositionLocalProvider(
                LocalDensity provides Density(density.density, fontScale = variant.fontScale),
                LocalLayoutDirection provides variant.layoutDirection,
                LocalConfiguration provides configuration,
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
                    // Stands in for the wallpaper, which the sheet and dialog sit on.
                    Box(modifier = Modifier.fillMaxSize().background(variant.wallpaperPaint).testTag(SCREEN_TAG)) {
                        if (variant.layoutDirection == LayoutDirection.Rtl) {
                            RtlSheetOnly(scene.state)
                        } else {
                            HomeScreen(state = scene.state, onEvent = {}, header = { SampleGlanceHeader() })
                        }
                    }
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(SCREEN_TAG).captureRoboImageWhenSettled(
            filePath = "src/test/screenshots/HomeSheet_${scene.name}_${variant.name}.png",
            roborazziOptions = screenshotOptions(),
            waitForIdle = composeRule::waitForIdle,
        )
    }

    internal enum class Scene(val state: HomeUiState.Ready) {
        /** A tap on a paused work app asks before opening it. */
        PausedWork(sheetReady().copy(pausedPrompt = PreviewData.apps.first { it.label == "Teams" })),

        /** A folder row opens its sheet: the folder's apps, with Rename, Edit members and Delete folder. */
        FolderSheet(
            sheetReady().copy(
                folderSheet = FolderSheetContent(
                    folderId = "1",
                    name = "Work",
                    members = listOf("Docs", "Drive", "Tasks").map { name ->
                        FolderMember(
                            id = name,
                            name = name,
                            kind = FolderMember.Kind.App,
                            profile = ProfileKind.Personal,
                        )
                    },
                ),
            ),
        ),

        /** A long press opens the app sheet with the entry's real icon. */
        AppSheet(
            sheetReady().copy(optionsFor = appOptions()),
        ),
    }

    companion object {
        private const val SCREEN_TAG = "screen"

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} {1}")
        fun parameters(): List<Array<Any>> = Scene.entries.flatMap { scene ->
            listOf(
                ScreenshotVariant.Light,
                ScreenshotVariant.Dark,
                ScreenshotVariant.FontScale200,
                ScreenshotVariant.Rtl,
                ScreenshotVariant.DarkFontScale200,
                ScreenshotVariant.SeedColour,
                ScreenshotVariant.PureBlack,
            ).map { variant -> arrayOf(scene, variant) }
        }
    }
}

/** Sheets without [HomeContent], so Rtl is not overridden by the thumb-edge LTR surface. */
@Composable
private fun RtlSheetOnly(state: HomeUiState.Ready) {
    state.folderSheet?.let { HomeFolderSheet(it, state.preferences.thumbSide, onEvent = {}) }
    state.optionsFor?.let { options ->
        HomeAppSheet(
            options = options,
            thumbSide = state.preferences.thumbSide,
            notificationAccessGranted = state.notificationAccessGranted,
            onEvent = {},
        )
    }
    state.pausedPrompt?.let { app ->
        PausedWorkDialog(app = app, onTurnOn = {}, onDismiss = {})
    }
}

private fun sheetReady() = HomeUiState.Ready(
    favouriteItems = PreviewData.favouriteItems,
    sections = PreviewData.homeSections,
    workApps = WorkApps(isPaused = false, canPause = true),
    preferences = HomePreferences(),
)

private fun appOptions(): AppOptions {
    val app = PreviewData.entry("Messages", "M")
    return AppOptions(
        app,
        content = app.toSheetContent(
            isFavourite = false,
            isHomeApp = true,
            shortcuts = emptyList(),
        ),
    )
}
