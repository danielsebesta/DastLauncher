package dev.sebesta.dastlauncher.feature.home.ui

import android.content.Context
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
import dev.sebesta.dastlauncher.feature.home.HomeScreen
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Home in a short landscape window: the glance header takes much of the height, yet every favourite and every
 * suggestion can still be scrolled up above the bottom zone, whether the swipe starts on a row, on the empty-favourites
 * hint or on the header.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w780dp-h360dp-land-xxhdpi")
class HomeLandscapeTest {
    @get:Rule
    val compose = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()

    private fun show(state: HomeUiState.Ready) {
        compose.setContent {
            DastLauncherTheme {
                HomeScreen(
                    state = state,
                    onEvent = {},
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
        sections = PreviewData.sections,
        suggestedApps = PreviewData.suggestedApps,
    )

    private fun manyFavourites() = HomeUiState.Ready(
        favouriteItems = PreviewData.favouriteItems,
        sections = PreviewData.sections,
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

    private companion object {
        const val CLOCK = "19:55"
        const val DATE = "Mon 14 Dec"
        const val ALARM = "07:00"
        const val SWIPES = 4
        const val SWIPE_FROM = 0.7f
        const val SWIPE_TO = 0.2f
        const val SWIPE_SHARE = 0.5f
    }
}
