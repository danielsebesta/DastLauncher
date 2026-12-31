package dev.sebesta.dastlauncher.feature.glance

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTouchHeightIsEqualTo
import androidx.compose.ui.test.assertTouchWidthIsEqualTo
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.feature.glance.preview.GlancePreviewData
import dev.sebesta.dastlauncher.feature.glance.preview.GlancePreviewTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.LocalDate
import java.time.ZoneId

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h640dp-xhdpi")
internal class GlanceHeaderTest {
    @get:Rule
    val compose = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val events = mutableListOf<GlanceEvent>()

    private fun show(state: GlanceUiState = GlancePreviewData.alarm) {
        compose.setContent {
            GlancePreviewTheme { GlanceHeader(state = state, onEvent = { events += it }) }
        }
    }

    private fun label(text: String): String? =
        compose.onNodeWithText(text).fetchSemanticsNode().config[SemanticsActions.OnClick].label

    @Test
    fun theEndOfAModeIsShownAndLeadsToTheModes() {
        var changes = 0
        val end = LocalDate.now().atTime(14, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        compose.setContent {
            GlancePreviewTheme {
                GlanceHeader(
                    state = GlancePreviewData.alarm,
                    onEvent = { events += it },
                    modeEnd = GlanceModeEnd("Detox", end),
                    onChangeMode = { changes++ },
                )
            }
        }

        compose.onNodeWithContentDescription("Detox until 2:00", substring = true).performClick()

        assertEquals(1, changes)
        assertEquals(emptyList<GlanceEvent>(), events)
    }

    @Test
    fun aLongNameIsShortenedSoThatTheTimeStaysWhole() {
        val name = "Quiet evening with the family"
        compose.setContent {
            GlancePreviewTheme {
                GlanceHeader(state = GlancePreviewData.alarm, onEvent = {}, modeEnd = GlanceModeEnd(name, 0))
            }
        }

        assertEquals("Quiet evening with t…", name.shortenedModeName())
        assertEquals("Detox", "Detox".shortenedModeName())
        compose.onNodeWithContentDescription("$name until", substring = true).assertExists()
    }

    @Test
    fun withoutAKnownEndThereIsNoLineAboutTheMode() {
        show()
        compose.onNodeWithText("until", substring = true).assertDoesNotExist()
    }

    @Test
    fun tappingTheClockAsksForTheClock() {
        show()

        compose.onNodeWithText("14:30").performClick()

        assertEquals(listOf<GlanceEvent>(GlanceEvent.ClockTapped), events)
    }

    @Test
    fun longPressingTheClockOpensTheHomeMenuWithoutOpeningTheClock() {
        show()

        compose.onNodeWithText("14:30").performSemanticsAction(SemanticsActions.OnLongClick)

        assertEquals(listOf<GlanceEvent>(GlanceEvent.HeaderLongPressed), events)
    }

    @Test
    fun tappingTheDateAsksForTheCalendar() {
        show()

        compose.onNodeWithText("Sat 12 Dec").performClick()

        assertEquals(listOf<GlanceEvent>(GlanceEvent.DateTapped), events)
    }

    @Test
    fun tappingTheSlotAsksForWhatItShows() {
        show()

        compose.onNodeWithText(context.getString(R.string.glance_slot_alarm, "07:00")).performClick()

        assertEquals(listOf<GlanceEvent>(GlanceEvent.SlotTapped), events)
    }

    @Test
    fun eachLineAnnouncesWhatItOpens() {
        show()

        assertEquals(context.getString(R.string.glance_action_open_clock), label("14:30"))
        assertEquals(context.getString(R.string.glance_action_open_calendar), label("Sat 12 Dec"))
        assertEquals(
            context.getString(R.string.glance_action_open_alarm),
            label(context.getString(R.string.glance_slot_alarm, "07:00")),
        )
    }

    @Test
    fun theClickLabelNamesTheConfiguredTapAction() {
        show(
            GlancePreviewData.alarm.copy(
                clockTapAction = GlanceTapAction.OpenSearch,
                dateTapAction = GlanceTapAction.LockScreen,
            ),
        )

        assertEquals(context.getString(R.string.glance_action_open_search), label("14:30"))
        assertEquals(context.getString(R.string.glance_action_lock_screen), label("Sat 12 Dec"))
    }

    @Test
    fun anAppBoundTapReadsOpenTheApp() {
        show(GlancePreviewData.idle.copy(clockTapAction = GlanceTapAction.OpenApp("dev.example.app")))

        assertEquals(context.getString(R.string.glance_action_open_app), label("14:30"))
    }

    @Test
    fun aNothingTapHasNoClickLabel() {
        show(GlancePreviewData.idle.copy(clockTapAction = GlanceTapAction.Nothing))

        assertNull(
            compose.onNodeWithText("14:30").fetchSemanticsNode().config[SemanticsActions.OnClick].label,
        )
    }

    @Test
    fun everyHeaderLineOffersTheMenuAsATalkBackAction() {
        show()

        val menuLabel = context.getString(R.string.glance_action_open_menu)
        listOf("14:30", "Sat 12 Dec", context.getString(R.string.glance_slot_alarm, "07:00")).forEach { text ->
            val node = compose.onNodeWithText(text).fetchSemanticsNode()
            val action = node.config[SemanticsActions.CustomActions].first { it.label == menuLabel }
            compose.runOnUiThread { action.action() }
        }

        assertEquals(
            listOf(GlanceEvent.HeaderLongPressed, GlanceEvent.HeaderLongPressed, GlanceEvent.HeaderLongPressed),
            events,
        )
    }

    @Test
    fun aCalendarEventReadsItsTitleAndTimeAndOpensTheEvent() {
        show(GlancePreviewData.nextEvent)

        compose.onNodeWithContentDescription(context.getString(R.string.glance_slot_calendar_event, "Dentist", "16:30"))
            .performClick()

        assertEquals(listOf<GlanceEvent>(GlanceEvent.EventTapped), events)
        assertEquals(
            context.getString(R.string.glance_action_open_event),
            compose.onNodeWithContentDescription("Dentist", substring = true)
                .fetchSemanticsNode().config[SemanticsActions.OnClick].label,
        )
    }

    @Test
    fun aCalendarPromptAsksToShowTheNextEventAndAllowsCalendarAccess() {
        show(GlancePreviewData.calendarPrompt)

        compose.onNodeWithText(context.getString(R.string.glance_slot_calendar_prompt)).performClick()

        assertEquals(listOf<GlanceEvent>(GlanceEvent.SlotTapped), events)
        assertEquals(
            context.getString(R.string.glance_action_allow_calendar),
            label(context.getString(R.string.glance_slot_calendar_prompt)),
        )
    }

    @Test
    fun aBatterySlotReadsItsPercentAndOpensTheBatterySettings() {
        show(GlancePreviewData.charging)

        compose.onNodeWithText(context.getString(R.string.glance_slot_charging, 68)).assertIsDisplayed()
        assertEquals(
            context.getString(R.string.glance_action_open_battery),
            label(context.getString(R.string.glance_slot_charging, 68)),
        )
    }

    @Test
    fun doNotDisturbDrawsAMoonInTheContextLine() {
        show(GlancePreviewData.doNotDisturb)

        compose.onNodeWithContentDescription(context.getString(R.string.glance_do_not_disturb_on))
            .assertIsDisplayed()
        compose.onNodeWithText(context.getString(R.string.glance_slot_alarm, "07:00")).assertIsDisplayed()
    }

    @Test
    fun doNotDisturbAloneStillShowsTheMoon() {
        show(GlancePreviewData.idle.copy(doNotDisturbOn = true))

        compose.onNodeWithContentDescription(context.getString(R.string.glance_do_not_disturb_on))
            .assertIsDisplayed()
    }

    @Test
    fun tappingTheLoneMoonOpensDoNotDisturb() {
        show(GlancePreviewData.idle.copy(doNotDisturbOn = true))

        val moon = compose.onNodeWithContentDescription(context.getString(R.string.glance_do_not_disturb_on))
        moon.assertTouchHeightIsEqualTo(
            Sizes.MinTouchTarget,
        ).assertTouchWidthIsEqualTo(Sizes.MinTouchTarget).performClick()

        assertEquals(listOf<GlanceEvent>(GlanceEvent.DoNotDisturbTapped), events)
        assertEquals(
            context.getString(R.string.glance_action_open_do_not_disturb),
            moon.fetchSemanticsNode().config[SemanticsActions.OnClick].label,
        )
    }

    @Test
    fun aTapJustOutsideTheSlotStillOpensIt() {
        show()

        val slot = compose.onNodeWithText(context.getString(R.string.glance_slot_alarm, "07:00"))
        val height = slot.fetchSemanticsNode().size.height.toFloat()
        val touchTarget = with(compose.density) { Sizes.MinTouchTarget.toPx() }
        assertTrue(height < touchTarget)
        val reach = (touchTarget - height) / 2f
        slot.performTouchInput { click(Offset(centerX, bottom + reach * 0.5f)) }

        assertEquals(listOf<GlanceEvent>(GlanceEvent.SlotTapped), events)
    }

    @Test
    fun withoutDoNotDisturbThereIsNoMoon() {
        show(GlancePreviewData.alarm)

        compose.onNodeWithContentDescription(context.getString(R.string.glance_do_not_disturb_on))
            .assertDoesNotExist()
    }

    @Test
    fun theBatteryPercentFollowsTheDateWhenAnotherItemHoldsTheSlot() {
        show(GlancePreviewData.idle.copy(date = "Thu 17 Dec", batteryPercentOnDateLine = 97))

        compose.onNodeWithText("Thu 17 Dec").assertIsDisplayed()
        compose.onNodeWithContentDescription(
            context.getString(R.string.glance_slot_battery_percent, 97),
        ).assertIsDisplayed()
        compose.onNodeWithText("97%").assertDoesNotExist()
    }

    @Test
    fun everyItemOpensItsOwnTarget() {
        show(GlancePreviewData.everything)

        listOf("14:30", "Sat 12 Dec").forEach { compose.onNodeWithText(it).performClick() }
        compose.onNodeWithContentDescription("97%", substring = true).performClick()
        compose.onNodeWithText("6,240", substring = true).performClick()
        compose.onNodeWithContentDescription(context.getString(R.string.glance_do_not_disturb_on)).performClick()
        compose.onNodeWithContentDescription("Dentist", substring = true).performClick()
        compose.onNodeWithContentDescription("Pixel Buds", substring = true).performClick()

        assertEquals(
            listOf(
                GlanceEvent.ClockTapped,
                GlanceEvent.DateTapped,
                GlanceEvent.BatteryTapped,
                GlanceEvent.StepsTapped,
                GlanceEvent.DoNotDisturbTapped,
                GlanceEvent.EventTapped,
                GlanceEvent.BluetoothTapped,
            ),
            events,
        )
    }

    @Test
    fun aDateInDotsOpensTheCalendarAndNotTheClock() {
        show(
            GlancePreviewData.idle.copy(
                clockStyle = GlanceClockStyle.DotMatrix,
                dotMatrix = DotMatrixClockOptions(showDate = true),
                dateDots = "12.12.2026",
            ),
        )

        compose.onNodeWithContentDescription("Sat 12 Dec").performClick()

        assertEquals(listOf<GlanceEvent>(GlanceEvent.DateTapped), events)
    }

    @Test
    fun theMoonSharesTheLineOfTheDateSoTheLinesBelowStartTogether() {
        show(GlancePreviewData.longTexts)

        fun bounds(text: String) = compose.onNode(hasText(text) or hasContentDescription(text, substring = true))
            .fetchSemanticsNode().boundsInRoot
        val date = bounds("Sat 12 Dec")
        val moon = bounds(context.getString(R.string.glance_do_not_disturb_on))

        assertEquals(date.top, moon.top)
        assertEquals(date.right, moon.left)
        assertEquals(date.left, bounds("Quarterly").left)
        assertEquals(date.left, bounds("Living room").left)
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun aLongTitleIsShortenedAndItsTimeStaysWhole() {
        val drawn = mutableListOf<String>()
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(density = 2f, fontScale = 2f)) {
                GlancePreviewTheme {
                    Box(Modifier.width(280.dp)) {
                        GlanceEndingText(
                            title = "Quarterly planning with the whole design team",
                            ending = "16:30",
                            style = TextStyle(fontSize = 16.sp),
                        )
                    }
                }
            }
        }
        compose.onNodeWithText("16:30", substring = true).performSemanticsAction(SemanticsActions.GetTextLayoutResult) {
            val results = mutableListOf<TextLayoutResult>()
            it(results)
            assertEquals(2, results.single().lineCount)
            drawn += results.single().layoutInput.text.text
        }

        assertTrue(drawn.single(), drawn.single().endsWith("\u2026\u00A0\u00B7\u00A016:30"))
        assertTrue(drawn.single(), drawn.single().startsWith("Quarterly planning"))
    }

    @Test
    fun aTapOnTheEdgeOfAnItemStaysWithThatItem() {
        show(GlancePreviewData.everything)

        compose.onNodeWithText("Sat 12 Dec").performTouchInput {
            click(Offset(centerX, bottom - 1f))
            click(Offset(right - 1f, centerY))
        }
        compose.onNodeWithContentDescription("Dentist", substring = true).performTouchInput { click(Offset(1f, 1f)) }

        assertEquals(listOf(GlanceEvent.DateTapped, GlanceEvent.DateTapped, GlanceEvent.EventTapped), events)
    }

    @Test
    fun everyItemHasTheSameHeightAndTheItemsTouchWithoutGaps() {
        show(GlancePreviewData.everything)

        fun bounds(text: String) = compose
            .onNode(hasText(text, substring = true) or hasContentDescription(text, substring = true))
            .fetchSemanticsNode()
            .boundsInRoot
        val moon = context.getString(R.string.glance_do_not_disturb_on)
        val firstLine = listOf("Sat 12 Dec", moon, "97%", "6,240").map(::bounds)
        val lines = listOf("Sat 12 Dec", "Dentist", "Pixel Buds").map(::bounds)

        assertEquals(1, (firstLine + lines).map { it.height }.distinct().size)
        firstLine.zipWithNext { item, next -> assertEquals(item.right, next.left) }
        lines.zipWithNext { line, next -> assertEquals(line.bottom, next.top) }
    }

    @Test
    fun anEmptySlotDrawsNothing() {
        show(GlancePreviewData.idle)

        compose.onNodeWithText(context.getString(R.string.glance_slot_alarm, "07:00")).assertDoesNotExist()
        compose.onNodeWithText("14:30").assertIsDisplayed()
    }

    @Test
    fun tappingWeatherOpensTheWeatherApp() {
        show(GlancePreviewData.weather)

        compose.onNodeWithContentDescription(weatherSpoken()).performClick()

        assertEquals(listOf<GlanceEvent>(GlanceEvent.WeatherTapped), events)
        assertEquals(
            context.getString(R.string.glance_action_open_weather),
            compose.onNodeWithContentDescription(weatherSpoken())
                .fetchSemanticsNode()
                .config[SemanticsActions.OnClick]
                .label,
        )
    }

    @Test
    fun weatherOffersTheMenuAsATalkBackAction() {
        show(GlancePreviewData.weather)

        val menuLabel = context.getString(R.string.glance_action_open_menu)
        val node = compose.onNodeWithContentDescription(weatherSpoken()).fetchSemanticsNode()
        val action = node.config[SemanticsActions.CustomActions].first { it.label == menuLabel }
        compose.runOnUiThread { action.action() }

        assertEquals(listOf<GlanceEvent>(GlanceEvent.HeaderLongPressed), events)
    }

    private fun weatherSpoken(): String = context.getString(
        R.string.glance_weather_spoken_place,
        "8 °C",
        context.getString(R.string.glance_weather_rain),
        "Klatovy",
    )
}
