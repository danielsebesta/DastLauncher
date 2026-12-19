package dev.sebesta.dastlauncher.feature.home

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.Density
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.ColorSource
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DefaultSeedColor
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.core.testing.ScreenshotVariant
import dev.sebesta.dastlauncher.core.testing.captureRoboImageWhenSettled
import dev.sebesta.dastlauncher.core.testing.screenshotOptions
import dev.sebesta.dastlauncher.feature.glance.GlanceClockStyle
import dev.sebesta.dastlauncher.feature.glance.GlanceHeader
import dev.sebesta.dastlauncher.feature.glance.GlanceSlot
import dev.sebesta.dastlauncher.feature.glance.GlanceUiState
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Records the home column in light, dark, 200 % font scale and right to left, in dark at 200 % font scale and in a
 * seeded colour scheme, and the open A to Z list in pure black: at rest with only the header, the favourites
 * (folders included) and the action button, and with the A–Z list open behind its scrim.
 *
 * The column stacks from the header down: `AtRest` shows it under a short header, `TallHeader` under a tall one.
 *
 * Record with `./gradlew :feature:home:recordRoborazziDebug`; any other test run compares against the goldens in
 * `src/test/screenshots`.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h720dp-xhdpi")
internal class HomeScreenshotTest(
    private val screen: ScreenState,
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
                    pitchBlack = variant.pitchBlack,
                    colorSource = ColorSource.Seed(
                        variant.seedColorArgb?.let { Color(it.toInt()) } ?: DefaultSeedColor,
                    ),
                    wallpaper = variant.wallpaper,
                    reducedMotion = false,
                ) {
                    // Stands in for the wallpaper, which the text is drawn on.
                    Box(modifier = Modifier.fillMaxSize().background(variant.wallpaperPaint).testTag(SCREEN_TAG)) {
                        HomeScreen(state = screen.state, onEvent = {}, header = screen.header)
                    }
                }
            }
        }
        screen.interact(composeRule)
        composeRule.onNodeWithTag(SCREEN_TAG).captureRoboImageWhenSettled(
            filePath = "src/test/screenshots/${screen.name}_${variant.name}.png",
            roborazziOptions = screenshotOptions(),
            waitForIdle = composeRule::waitForIdle,
        )
    }

    internal enum class ScreenState(
        val state: HomeUiState.Ready,
        val interact: (ComposeContentTestRule) -> Unit = {},
        val header: @Composable () -> Unit = { SampleGlanceHeader() },
    ) {
        AtRest(ready()),

        /** A two-line clock and a calendar line: the first favourite follows as closely as under a short header. */
        TallHeader(ready(), header = { TallGlanceHeader() }),
        LeftThumb(ready(ThumbSide.Left)),
        NoFavourites(ready().copy(favouriteItems = emptyList())),

        /** "Show alphabet on home" on: the rail's glyphs show at rest too. */
        AlphabetShown(ready().copy(preferences = HomePreferences(showAlphabetOnHome = true))),
        ScrolledToC(ready(), interact = { rule -> rule.jumpTo(entry = 3f) }),

        /** Terminal Settings section at the list bottom, with the gear rail entry selected. */
        ListBottom(
            ready(),
            interact = { rule -> rule.jumpTo(entry = (PreviewData.sections.size + 1).toFloat()) },
        ),

        /** The synthetic "DastLauncher" section after the "#" section: recent apps plus its settings row. */
        DastLauncherSection(
            ready().copy(dastLauncherSection = PreviewData.dastLauncherSection),
            interact = { rule -> rule.jumpTo(entry = PreviewData.sections.size.toFloat()) },
        ),
        Scrubbing(ready(), interact = { rule -> rule.touchRail() }),

        /** Home as it looks after "Look around first", or on any start while another app is the home app. */
        NotHomeCard(ready().copy(showNotHomeCard = true)),

        /** A favourite the system has suspended: greyscale icon, secondary label colour, "Paused" tag. */
        SuspendedApp(
            ready().copy(
                favouriteItems = PreviewData.favourites.mapIndexed { index, entry ->
                    HomeFavourite.App(if (index == 0) entry.copy(isSuspended = true) else entry)
                },
            ),
        ),

        /** A folder after the plain favourites: stacked icons, its name and how many apps it holds. */
        FolderRow(ready().copy(favouriteItems = PreviewData.favouriteItemsWithFolder)),

        /** A folder holding one app: its icon fills the grid's square instead of a quarter of it. */
        FolderRowSingle(
            ready().copy(
                favouriteItems = PreviewData.favouriteItemsWithFolder.map { item ->
                    if (item is HomeFavourite.Folder) item.copy(members = item.members.take(1)) else item
                },
            ),
        ),

        /** The most-used apps filling the end of the favourites block, each with its dismiss button (parity H5). */
        SuggestedApps(
            ready().copy(
                favouriteItems = PreviewData.favouriteItems.take(VISIBLE_FAVOURITES),
                suggestedApps = PreviewData.suggestedApps,
            ),
        ),

        /** The same block after the first suggestion was dismissed: it is gone, the rest stay (parity H5). */
        SuggestionDismissed(
            ready().copy(
                favouriteItems = PreviewData.favouriteItems.take(VISIBLE_FAVOURITES),
                suggestedApps = PreviewData.suggestedApps.drop(FIRST_SUGGESTION),
            ),
        ),

        /** "Move clock & favourites", with the block already moved down: the divider, reset and the drag handle. */
        MovingBlock(ready().copy(movingBlock = true, preferences = HomePreferences(blockOffsetDp = MOVED_DP))),
    }

    companion object {
        private const val SCREEN_TAG = "screen"
        private const val FIRST_SUGGESTION = 1

        /** Favourites kept in the suggestion states so the suggestion rows stay on the first screen. */
        private const val VISIBLE_FAVOURITES = 3

        private const val MOVED_DP = 48

        private val CORE_VARIANTS = setOf(
            ScreenshotVariant.Light,
            ScreenshotVariant.Dark,
            ScreenshotVariant.FontScale200,
            ScreenshotVariant.Rtl,
        )

        private val CORE_VARIANT_SCREENS =
            setOf(ScreenState.MovingBlock, ScreenState.TallHeader, ScreenState.FolderRowSingle)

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
                ScreenshotVariant.PureBlack,
            )
                .filter { variant -> variant != ScreenshotVariant.PureBlack || screen == ScreenState.ScrolledToC }
                .filter { variant -> screen !in CORE_VARIANT_SCREENS || variant in CORE_VARIANTS }
                .map { variant -> arrayOf(screen, variant) }
        }
    }
}

private fun ready(thumbSide: ThumbSide = ThumbSide.Right) = HomeUiState.Ready(
    favouriteItems = PreviewData.favouriteItems,
    sections = PreviewData.homeSections,
    workApps = WorkApps(isPaused = false, canPause = true),
    preferences = HomePreferences(thumbSide = thumbSide),
)

@Composable
private fun TallGlanceHeader() {
    GlanceHeader(
        GlanceUiState(
            clock = "14:30",
            date = "Sat 12 Dec",
            slot = GlanceSlot.CalendarEvent("Design review", "15:00", beginMillis = 0, endMillis = 0, eventId = 1),
            clockStyle = GlanceClockStyle.BoldTwoLine,
        ),
        onEvent = {},
    )
}

private const val FINGER_HEIGHT_SHARE = 1f / 3f

private fun railName(): String = ApplicationProvider.getApplicationContext<Context>()
    .getString(R.string.home_rail_name)

private fun ComposeContentTestRule.jumpTo(entry: Float) {
    onNodeWithContentDescription(railName()).performSemanticsAction(SemanticsActions.SetProgress) { it(entry) }
    waitForIdle()
}

/** A finger held on the rail, a third of the way down, as while scrubbing. */
private fun ComposeContentTestRule.touchRail() {
    val strip = onNodeWithContentDescription(railName()).fetchSemanticsNode().boundsInRoot
    onRoot().performTouchInput { down(Offset(strip.center.x, strip.top + strip.height * FINGER_HEIGHT_SHARE)) }
    waitForIdle()
}
