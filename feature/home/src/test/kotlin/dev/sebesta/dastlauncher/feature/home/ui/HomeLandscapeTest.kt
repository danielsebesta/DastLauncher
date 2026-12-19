package dev.sebesta.dastlauncher.feature.home.ui

import android.content.Context
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.glance.GlanceHeader
import dev.sebesta.dastlauncher.feature.glance.GlanceSlot
import dev.sebesta.dastlauncher.feature.glance.GlanceUiState
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.HomeScreen
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Home in a short landscape window: the glance header takes much of the height, yet every favourite and every
 * suggestion can still be scrolled up above the bottom zone, whether the swipe starts on a row, on the empty-favourites
 * hint, on empty space or on the header, by a drag or a fling. There the column ends, because the A–Z list is not part
 * of it until the rail or a jump opens it (home and rail spec rule 1), so a further swipe up opens search instead of
 * doing nothing; and once the list is open, a drag reaches its very last row.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w780dp-h360dp-land-xxhdpi")
class HomeLandscapeTest {
    @get:Rule
    val compose = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val events = mutableListOf<HomeEvent>()

    private fun show(state: HomeUiState.Ready) {
        compose.setContent {
            DastLauncherTheme {
                HomeScreen(
                    state = state,
                    onEvent = { events += it },
                    header = {
                        GlanceHeader(
                            state = GlanceUiState(clock = CLOCK, date = DATE, slot = GlanceSlot.Alarm(ALARM)),
                            onEvent = {},
                        )
                    },
                )
            }
        }
    }

    private fun noFavourites() = HomeUiState.Ready(
        favouriteItems = emptyList(),
        sections = PreviewData.homeSections,
        suggestedApps = PreviewData.suggestedApps,
    )

    private fun manyFavourites() = HomeUiState.Ready(
        favouriteItems = PreviewData.favouriteItems,
        sections = PreviewData.homeSections,
        suggestedApps = PreviewData.suggestedApps,
    )

    private fun bottomOf(label: String): Float {
        val node = compose.onNodeWithText(label).fetchSemanticsNode()
        return node.positionInRoot.y + node.size.height
    }

    private fun windowHeight() = compose.onRoot().fetchSemanticsNode().boundsInRoot.bottom

    /** Robolectric reports no system bars, so in a compact window the rows may run to the window's bottom edge. */
    private fun assertFullyAboveTheBottom(label: String) {
        val bottom = bottomOf(label)
        val height = windowHeight()
        assertTrue("$label ends at $bottom in a window $height tall", bottom <= height)
    }

    /** A row the lazy column has not composed yet is below the bottom too. */
    private fun assertBelowTheBottom(label: String) {
        if (compose.onAllNodesWithText(label).fetchSemanticsNodes().isEmpty()) return
        val bottom = bottomOf(label)
        val height = windowHeight()
        assertTrue("$label ends at $bottom, inside a window $height tall before any scroll", bottom > height)
    }

    private fun swipeUpUntilEnd(start: () -> Unit) {
        repeat(SWIPES) {
            start()
            compose.waitForIdle()
        }
    }

    @Test
    fun theLastSuggestionScrollsIntoViewFromTheEmptyFavouritesHint() {
        show(noFavourites())
        assertBelowTheBottom(PreviewData.suggestedApps.last().label)

        swipeUpUntilEnd {
            compose.onNodeWithText(context.getString(R.string.home_empty_favourites))
                .performTouchInput { swipeUp(startY = centerY, endY = centerY - windowHeight() * SWIPE_SHARE) }
        }

        assertFullyAboveTheBottom(PreviewData.suggestedApps.last().label)
    }

    @Test
    fun theLastSuggestionScrollsIntoViewFromARow() {
        show(manyFavourites())
        assertBelowTheBottom(PreviewData.suggestedApps.last().label)

        swipeUpUntilEnd {
            compose.onNodeWithTag(HomeTestTags.APP_LIST).performTouchInput {
                swipeUp(startY = bottom * SWIPE_FROM, endY = bottom * SWIPE_TO)
            }
        }

        assertFullyAboveTheBottom(PreviewData.suggestedApps.last().label)
    }

    @Test
    fun theLastSuggestionScrollsIntoViewFromTheHeader() {
        show(noFavourites())
        val label = PreviewData.suggestedApps.last().label
        assertBelowTheBottom(label)

        compose.onNodeWithText(DATE).performTouchInput {
            swipeUp(startY = centerY, endY = centerY - windowHeight() * SWIPE_SHARE)
        }
        compose.waitForIdle()

        assertFullyAboveTheBottom(label)
    }

    @Test
    fun theLastSuggestionScrollsIntoViewFromASuggestedRow() {
        show(noFavourites())
        val label = PreviewData.suggestedApps.last().label
        assertBelowTheBottom(label)

        swipeUpUntilEnd {
            compose.onNodeWithText(PreviewData.suggestedApps.first().label).performTouchInput {
                swipeUp(startY = centerY, endY = centerY - windowHeight() * SWIPE_SHARE)
            }
        }

        assertFullyAboveTheBottom(label)
    }

    @Test
    fun theLastSuggestionScrollsIntoViewFromEmptySpaceBesideTheRows() {
        show(noFavourites())
        val label = PreviewData.suggestedApps.last().label
        assertBelowTheBottom(label)

        swipeUpUntilEnd {
            val hint = compose.onNodeWithText(context.getString(R.string.home_empty_favourites)).fetchSemanticsNode()
            val y = hint.boundsInRoot.center.y
            compose.onRoot().performTouchInput {
                swipeUp(startY = y, endY = y - windowHeight() * SWIPE_SHARE)
            }
        }

        assertFullyAboveTheBottom(label)
    }

    @Test
    fun aFlingOnTheHeaderCarriesTheColumnToItsEnd() {
        show(noFavourites())
        val label = PreviewData.suggestedApps.last().label
        assertBelowTheBottom(label)

        compose.onNodeWithText(DATE).performTouchInput {
            swipeUp(startY = centerY, endY = centerY - windowHeight() * FLING_SHARE, durationMillis = FLING_MILLIS)
        }
        compose.waitForIdle()

        assertFullyAboveTheBottom(label)
    }

    @Test
    fun atTheEndOfTheColumnAFurtherSwipeUpOpensSearch() {
        show(noFavourites())
        val label = PreviewData.suggestedApps.last().label

        swipeUpUntilEnd {
            compose.onNodeWithTag(HomeTestTags.APP_LIST).performTouchInput {
                swipeUp(startY = bottom * SWIPE_FROM, endY = bottom * SWIPE_TO)
            }
        }

        assertFullyAboveTheBottom(label)
        assertTrue("a swipe up at the column's end opens search", HomeEvent.OpenSearchRequested in events)
    }

    @Test
    fun aSwipeUpThatCanStillScrollTheColumnDoesNotOpenSearch() {
        show(noFavourites())

        compose.onNodeWithText(context.getString(R.string.home_empty_favourites)).performTouchInput {
            swipeUp(startY = centerY, endY = centerY - windowHeight() * SWIPE_SHARE)
        }
        compose.waitForIdle()

        assertFalse(HomeEvent.OpenSearchRequested in events)
    }

    @Test
    fun withTheListOpenADragReachesItsLastRow() {
        show(manyFavourites())
        val openList = compose.onNodeWithTag(HomeTestTags.APP_LIST)
            .fetchSemanticsNode()
            .config[SemanticsActions.CustomActions]
            .first { it.label == context.getString(R.string.home_action_open_app_list) }
        compose.runOnUiThread { openList.action() }
        compose.waitForIdle()

        repeat(LIST_SWIPES) {
            compose.onNodeWithTag(HomeTestTags.APP_LIST).performTouchInput {
                swipeUp(startY = bottom * SWIPE_FROM, endY = bottom * SWIPE_TO)
            }
            compose.waitForIdle()
        }

        // The Settings row is the column's last; its heading says "Settings" too, and sits above it.
        val settings = compose.onAllNodesWithText(context.getString(R.string.home_settings_row))
            .fetchSemanticsNodes()
            .maxBy { it.boundsInRoot.bottom }
        val bottom = settings.boundsInRoot.bottom
        assertTrue("the Settings row ends at $bottom in a window ${windowHeight()} tall", bottom <= windowHeight())
        assertTrue("the Settings row is on screen", settings.boundsInRoot.top >= 0f)
        assertFalse(HomeEvent.OpenSearchRequested in events)
    }

    private companion object {
        const val CLOCK = "19:55"
        const val DATE = "Mon 14 Dec"
        const val ALARM = "07:00"
        const val SWIPES = 4
        const val SWIPE_FROM = 0.7f
        const val SWIPE_TO = 0.2f
        const val SWIPE_SHARE = 0.5f
        const val FLING_SHARE = 0.25f
        const val FLING_MILLIS = 40L
        const val LIST_SWIPES = 40
    }
}
