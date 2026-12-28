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
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.core.model.RailLook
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
import dev.sebesta.dastlauncher.feature.home.data.toHomeSections
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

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

        TallHeader(ready(), header = { TallGlanceHeader() }),
        LeftThumb(ready(ThumbSide.Left)),
        NoFavourites(ready().copy(favouriteItems = emptyList())),

        AlphabetShown(ready().copy(preferences = HomePreferences(showAlphabetOnHome = true))),
        AlphabetHidden(ready().copy(preferences = HomePreferences(showAlphabetOnHome = false))),
        AlphabetHiddenListOpen(
            ready().copy(preferences = HomePreferences(showAlphabetOnHome = false)),
            interact = { rule -> rule.jumpTo(entry = 3f) },
        ),
        ScrolledToC(ready(), interact = { rule -> rule.jumpTo(entry = 3f) }),

        ListBottom(
            ready(),
            interact = { rule -> rule.jumpTo(entry = (PreviewData.sections.size + 1).toFloat()) },
        ),

        RailCompact(ready().copy(preferences = HomePreferences(railLook = RailLook(letterSp = 15)))),
        RailTight(
            ready().copy(preferences = HomePreferences(railLook = RailLook(spacingPercent = 0))),
            interact = { rule -> rule.jumpTo(entry = 3f) },
        ),
        RailLarge(ready().copy(preferences = HomePreferences(railLook = RailLook(letterSp = 23)))),
        RailLargeLeft(
            ready().copy(preferences = HomePreferences(railLook = RailLook(letterSp = 23), thumbSide = ThumbSide.Left)),
            interact = { rule -> rule.jumpTo(entry = 3f) },
        ),
        RailLargeFullAlphabet(
            ready().copy(
                sections = ('A'..'Z').map { letter ->
                    AppSection("$letter", listOf(PreviewData.entry("$letter app", "$letter")))
                }.toHomeSections(),
                preferences = HomePreferences(railLook = RailLook(letterSp = 23)),
            ),
            interact = { rule -> rule.jumpTo(entry = 9f) },
        ),

        Scrubbing(ready(), interact = { rule -> rule.touchRail() }),

        ScrubbingDeep(ready(), interact = { rule -> rule.touchRailAndPullDeep() }),

        ScrubbingDodged(ready(), interact = { rule -> rule.touchRailAndPullFarInward() }),

        NotHomeCard(ready().copy(showNotHomeCard = true)),

        SuspendedApp(
            ready().copy(
                favouriteItems = PreviewData.favourites.mapIndexed { index, entry ->
                    HomeFavourite.App(if (index == 0) entry.copy(isSuspended = true) else entry)
                },
            ),
        ),

        FolderRow(ready().copy(favouriteItems = PreviewData.favouriteItemsWithFolder)),

        FolderRowSingle(
            ready().copy(
                favouriteItems = PreviewData.favouriteItemsWithFolder.map { item ->
                    if (item is HomeFavourite.Folder) item.copy(members = item.members.take(1)) else item
                },
            ),
        ),

        Reordering(
            ready().copy(favouriteItems = PreviewData.favouriteItemsWithFolder, editingFavourites = true),
        ),

        SuggestedApps(
            ready().copy(
                favouriteItems = PreviewData.favouriteItems.take(VISIBLE_FAVOURITES),
                suggestedApps = PreviewData.suggestedApps,
            ),
        ),

        SuggestionDismissed(
            ready().copy(
                favouriteItems = PreviewData.favouriteItems.take(VISIBLE_FAVOURITES),
                suggestedApps = PreviewData.suggestedApps.drop(FIRST_SUGGESTION),
            ),
        ),

        MovingBlock(ready().copy(movingBlock = true, preferences = HomePreferences(blockOffsetDp = MOVED_DP))),
    }

    companion object {
        private const val SCREEN_TAG = "screen"
        private const val FIRST_SUGGESTION = 1

        private const val VISIBLE_FAVOURITES = 3

        private const val MOVED_DP = 48

        private val CORE_VARIANTS = setOf(
            ScreenshotVariant.Light,
            ScreenshotVariant.Dark,
            ScreenshotVariant.FontScale200,
            ScreenshotVariant.Rtl,
        )

        private val CORE_VARIANT_SCREENS =
            setOf(
                ScreenState.RailCompact,
                ScreenState.RailTight,
                ScreenState.RailLarge,
                ScreenState.RailLargeLeft,
                ScreenState.RailLargeFullAlphabet,
                ScreenState.AlphabetHidden,
                ScreenState.AlphabetHiddenListOpen,
                ScreenState.MovingBlock,
                ScreenState.TallHeader,
                ScreenState.FolderRowSingle,
                ScreenState.ScrubbingDeep,
                ScreenState.ScrubbingDodged,
            )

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
            event = GlanceSlot.CalendarEvent("Design review", "15:00", beginMillis = 0, endMillis = 0, eventId = 1),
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

private fun ComposeContentTestRule.touchRail() {
    val strip = onNodeWithContentDescription(railName()).fetchSemanticsNode().boundsInRoot
    onRoot().performTouchInput { down(Offset(strip.center.x, strip.top + strip.height * FINGER_HEIGHT_SHARE)) }
    waitForIdle()
}

private fun ComposeContentTestRule.touchRailAndPullDeep() {
    val window = onRoot().fetchSemanticsNode().boundsInRoot
    val strip = onNodeWithContentDescription(railName()).fetchSemanticsNode().boundsInRoot
    val start = Offset(strip.center.x, strip.top + strip.height * FINGER_HEIGHT_SHARE)
    onRoot().performTouchInput {
        down(start)
        moveTo(Offset(window.left + window.width * DEEP_PULL_SHARE, start.y))
    }
    waitForIdle()
}

private fun ComposeContentTestRule.touchRailAndPullFarInward() {
    val window = onRoot().fetchSemanticsNode().boundsInRoot
    val strip = onNodeWithContentDescription(railName()).fetchSemanticsNode().boundsInRoot
    val start = Offset(strip.center.x, strip.top + strip.height * FINGER_HEIGHT_SHARE)
    onRoot().performTouchInput {
        down(start)
        moveTo(Offset(window.left + DODGE_PULL_INSET_PX, start.y))
    }
    waitForIdle()
}

private const val DEEP_PULL_SHARE = 0.36f
private const val DODGE_PULL_INSET_PX = 20f
