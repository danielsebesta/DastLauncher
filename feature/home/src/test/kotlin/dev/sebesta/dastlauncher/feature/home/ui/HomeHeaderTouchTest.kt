package dev.sebesta.dastlauncher.feature.home.ui

import android.content.Context
import androidx.compose.material3.Text
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.glance.GlanceClockStyle
import dev.sebesta.dastlauncher.feature.glance.GlanceEvent
import dev.sebesta.dastlauncher.feature.glance.GlanceHeader
import dev.sebesta.dastlauncher.feature.glance.GlanceSlot
import dev.sebesta.dastlauncher.feature.glance.GlanceUiState
import dev.sebesta.dastlauncher.feature.home.HomeScreen
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The real glance header inside home: it takes its own touches and keeps its actions. Robolectric does not reproduce
 * Compose's pruning of covered nodes from the accessibility tree, so the touch tests are what guard the drawing order.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xxhdpi")
class HomeHeaderTouchTest {
    @get:Rule
    val compose = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val events = mutableListOf<GlanceEvent>()

    private fun show(clockStyle: GlanceClockStyle = GlanceClockStyle.Default) {
        compose.setContent {
            DastLauncherTheme {
                HomeScreen(
                    state = HomeUiState.Ready(
                        favouriteItems = PreviewData.favouriteItems,
                        sections = PreviewData.homeSections,
                        showNotHomeCard = true,
                    ),
                    onEvent = {},
                    header = {
                        GlanceHeader(
                            state = GlanceUiState(
                                clock = CLOCK,
                                date = DATE,
                                slot = GlanceSlot.Alarm(ALARM),
                                clockStyle = clockStyle,
                            ),
                            onEvent = { events += it },
                        )
                    },
                    setupCards = { Text("Setup card") },
                )
            }
        }
    }

    private fun slot() = compose.onNodeWithText(ALARM, substring = true)

    @Test
    fun aTapOnEachHeaderLineReachesTheHeader() {
        show()

        compose.onNodeWithText(CLOCK).performClick()
        compose.onNodeWithText(DATE).performClick()
        slot().performClick()

        assertEquals(listOf(GlanceEvent.ClockTapped, GlanceEvent.DateTapped, GlanceEvent.SlotTapped), events)
    }

    @Test
    fun aLongPressOnEachHeaderLineReachesTheHeader() {
        show()

        compose.onNodeWithText(CLOCK).performTouchInput { longClick() }
        compose.onNodeWithText(DATE).performTouchInput { longClick() }
        slot().performTouchInput { longClick() }

        assertEquals(List(3) { GlanceEvent.HeaderLongPressed }, events)
    }

    @Test
    fun theTwoLineClockTakesItsTouchesToo() {
        show(GlanceClockStyle.BoldTwoLine)

        compose.onNodeWithContentDescription(CLOCK).performClick()
        compose.onNodeWithContentDescription(CLOCK).performTouchInput { longClick() }

        assertEquals(listOf(GlanceEvent.ClockTapped, GlanceEvent.HeaderLongPressed), events)
    }

    @Test
    fun theFavouritesStartUnderTheOneLineHeader() = assertFavouritesUnderTheHeader(GlanceClockStyle.Default)

    @Test
    fun theFavouritesStartUnderTheTwoLineHeader() = assertFavouritesUnderTheHeader(GlanceClockStyle.BoldTwoLine)

    private fun assertFavouritesUnderTheHeader(clockStyle: GlanceClockStyle) {
        show(clockStyle)

        val headerBottom = slot().fetchSemanticsNode().boundsInRoot.bottom
        val firstRow = compose.onNodeWithText("Setup card").fetchSemanticsNode().boundsInRoot.top

        assertTrue("header ends at $headerBottom, the column starts at $firstRow", headerBottom <= firstRow)
    }

    @Test
    fun theHeaderLinesExposeTapAndLongPressInTheSemanticsTree() {
        show()

        listOf(compose.onNodeWithText(CLOCK), compose.onNodeWithText(DATE), slot()).forEach {
            it.assertIsDisplayed()
                .assertHasClickAction()
                .assert(SemanticsMatcher.keyIsDefined(SemanticsActions.OnLongClick))
        }
    }

    @Test
    fun underTheOpenAppListTheHeaderIsNotPlaced() {
        show()

        val openList = compose.onNodeWithTag(HomeTestTags.APP_LIST)
            .fetchSemanticsNode()
            .config[SemanticsActions.CustomActions]
            .first { it.label == context.getString(R.string.home_action_open_app_list) }
        compose.runOnUiThread { openList.action() }
        compose.waitForIdle()

        compose.onNodeWithText(CLOCK).assertIsNotDisplayed()
    }

    private companion object {
        const val CLOCK = "19:55"
        const val DATE = "Mon 14 Dec"
        const val ALARM = "07:00"
    }
}
