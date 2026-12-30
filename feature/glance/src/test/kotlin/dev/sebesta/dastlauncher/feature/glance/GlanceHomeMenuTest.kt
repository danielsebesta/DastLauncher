package dev.sebesta.dastlauncher.feature.glance

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.feature.glance.preview.GlancePreviewTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h800dp-xhdpi")
internal class GlanceHomeMenuTest {
    @get:Rule
    val compose = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val events = mutableListOf<GlanceEvent>()
    private var addWidget = 0
    private var openSettings = 0
    private var goFavourites = 0
    private var moveResize = 0
    private var moveBlock = 0
    private var dismissed = 0
    private var summaries = 0

    private fun show(
        state: GlanceHomeMenuState = GlanceHomeMenuState(
            nextEvent = false,
            batteryPercentage = false,
            mediaControlsAvailable = false,
            mediaControlsHidden = false,
        ),
        widgetPlaced: Boolean = false,
    ) {
        compose.setContent {
            GlancePreviewTheme {
                GlanceHomeMenuContent(
                    state = state,
                    onEvent = { events += it },
                    host = GlanceHomeMenuHost(
                        onAddWidget = { addWidget++ },
                        onOpenSettings = { openSettings++ },
                        onGoToFavourites = { goFavourites++ },
                        onMoveResizeWidget = { moveResize++ },
                        widgetPlaced = widgetPlaced,
                        onMoveClockAndFavourites = { moveBlock++ },
                    ),
                    onDismiss = { dismissed++ },
                    onOpenNotificationSummary = { summaries++ },
                )
            }
        }
    }

    @Test
    fun theGlanceGroupShowsClockCalendarAddWidgetAndBattery() {
        show()

        compose.onNodeWithText(context.getString(R.string.glance_menu_clock_style)).assertIsDisplayed()
        compose.onNodeWithText(context.getString(R.string.glance_menu_calendar)).assertIsDisplayed()
        compose.onNodeWithText(context.getString(R.string.glance_menu_add_widget)).assertIsDisplayed()
        compose.onNodeWithText(context.getString(R.string.glance_menu_battery_percentage)).assertIsDisplayed()
        compose.onNodeWithText(context.getString(R.string.glance_menu_move_resize_widget)).assertDoesNotExist()
        compose.onNodeWithText(context.getString(R.string.glance_menu_show_media)).assertDoesNotExist()
    }

    @Test
    fun moveResizeShowsOnlyWhenAWidgetIsPlaced() {
        show(widgetPlaced = true)

        compose.onNodeWithText(context.getString(R.string.glance_menu_move_resize_widget)).assertIsDisplayed()
    }

    @Test
    fun mediaSwitchShowsOnlyWhenASessionQualifies() {
        show(
            state = GlanceHomeMenuState(
                nextEvent = false,
                batteryPercentage = false,
                mediaControlsAvailable = true,
                mediaControlsHidden = true,
            ),
        )

        compose.onNodeWithText(context.getString(R.string.glance_menu_show_media)).assertIsDisplayed()
    }

    @Test
    fun calendarAndBatterySwitchesWriteThroughGlanceEvents() {
        show(
            state = GlanceHomeMenuState(
                nextEvent = false,
                batteryPercentage = false,
                mediaControlsAvailable = false,
                mediaControlsHidden = false,
            ),
        )

        compose.onNodeWithText(context.getString(R.string.glance_menu_calendar)).performClick()
        compose.onNodeWithText(context.getString(R.string.glance_menu_battery_percentage)).performClick()

        assertEquals(
            listOf(
                GlanceEvent.NextEventChanged(true),
                GlanceEvent.BatteryPercentageChanged(true),
            ),
            events,
        )
    }

    @Test
    fun quickActionsCallTheHomeHostAndDismiss() {
        show(widgetPlaced = true)

        compose.onNodeWithText(context.getString(R.string.glance_menu_add_widget)).performClick()
        compose.onNodeWithText(context.getString(R.string.glance_menu_move_resize_widget)).performClick()
        compose.onNodeWithText(context.getString(R.string.glance_menu_go_to_favourites)).performClick()
        compose.onNodeWithText(context.getString(R.string.glance_menu_settings)).performClick()

        assertEquals(1, addWidget)
        assertEquals(1, moveResize)
        assertEquals(1, goFavourites)
        assertEquals(1, openSettings)
        assertEquals(4, dismissed)
    }

    @Test
    fun theMoveRowFollowsTheClockStyle() {
        show()

        val tops = listOf(
            R.string.glance_menu_clock_style,
            R.string.glance_menu_move_block,
            R.string.glance_menu_calendar,
        ).map { compose.onNodeWithText(context.getString(it)).fetchSemanticsNode().positionInRoot.y }

        assertEquals(tops.sorted(), tops)
        assertEquals(tops.size, tops.toSet().size)
    }

    @Test
    fun theMoveRowOpensHomesEditModeAndDismisses() {
        show()

        compose.onNodeWithText(context.getString(R.string.glance_menu_move_block)).performClick()

        assertEquals(1, moveBlock)
        assertEquals(1, dismissed)
    }

    @Test
    fun theSummaryRowClosesTheMenuAndOpensTheSummary() {
        show()

        compose.onNodeWithText(context.getString(R.string.glance_menu_notification_summary)).performClick()

        assertEquals(1, summaries)
        assertEquals(1, dismissed)
    }

    @Test
    fun mediaSwitchTogglesVisibility() {
        show(
            state = GlanceHomeMenuState(
                nextEvent = false,
                batteryPercentage = false,
                mediaControlsAvailable = true,
                mediaControlsHidden = false,
            ),
        )

        compose.onNodeWithText(context.getString(R.string.glance_menu_show_media)).performClick()

        assertEquals(listOf<GlanceEvent>(GlanceEvent.MediaVisibilityToggled), events)
    }

    @Test
    fun theClockStyleRowShowsTheNameOfTheCurrentStyle() {
        show(
            state = GlanceHomeMenuState(
                nextEvent = false,
                batteryPercentage = false,
                mediaControlsAvailable = false,
                mediaControlsHidden = false,
                clockStyle = GlanceClockStyle.TonalTwoLine,
                clock = "14:30",
            ),
        )

        compose.onNodeWithText(context.getString(R.string.glance_clock_style_tonal_two_line)).assertIsDisplayed()
    }

    @Test
    fun theClockStyleRowOpensTheGridAndAStyleAppliesAndCloses() {
        show(
            state = GlanceHomeMenuState(
                nextEvent = false,
                batteryPercentage = false,
                mediaControlsAvailable = false,
                mediaControlsHidden = false,
                clock = "14:30",
            ),
        )

        compose.onNodeWithText(context.getString(R.string.glance_menu_clock_style)).performClick()
        compose.onNodeWithText(context.getString(R.string.glance_clock_style_divider)).performClick()

        assertEquals(listOf<GlanceEvent>(GlanceEvent.ClockStyleChanged(GlanceClockStyle.Divider)), events)
        compose.onNodeWithText(context.getString(R.string.glance_clock_style_divider)).assertDoesNotExist()
    }
}
