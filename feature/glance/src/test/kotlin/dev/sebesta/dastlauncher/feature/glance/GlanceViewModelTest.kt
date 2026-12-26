package dev.sebesta.dastlauncher.feature.glance

import android.content.Context
import android.provider.Settings
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.model.WeatherCondition
import dev.sebesta.dastlauncher.core.model.WeatherSnapshot
import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import dev.sebesta.dastlauncher.data.notifications.CompanionBattery
import dev.sebesta.dastlauncher.feature.glance.bluetooth.BluetoothAccess
import dev.sebesta.dastlauncher.feature.glance.bluetooth.BluetoothDeviceOverride
import dev.sebesta.dastlauncher.feature.glance.bluetooth.BluetoothDeviceSnapshot
import dev.sebesta.dastlauncher.feature.glance.domain.BatteryMode
import dev.sebesta.dastlauncher.feature.glance.steps.FakeStepsPreferences
import dev.sebesta.dastlauncher.feature.glance.steps.FakeStepsSource
import dev.sebesta.dastlauncher.feature.glance.weather.FakeWeatherPreferences
import dev.sebesta.dastlauncher.feature.glance.weather.WeatherUnit
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar
import java.util.TimeZone

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "en-rGB")
internal class GlanceViewModelTest {
    @get:Rule
    val dispatcher = MainDispatcherRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val clock = FakeGlanceClock(GlanceTimeText(context))
    private val slots = FakeGlanceSlots()
    private val battery = FakeBatterySource()
    private val launcher = FakeGlanceLauncher()
    private val calendarAccess = FakeCalendarAccess()
    private val doNotDisturb = FakeDoNotDisturbSource()
    private val mediaVisibility = FakeGlanceMediaVisibility()
    private val preferences = FakeMutableGlancePreferences()
    private val bluetooth = FakeBluetoothGlanceSource()
    private val bluetoothPreferences = FakeMutableBluetoothGlancePreferences()
    private val stepsSource = FakeStepsSource()
    private val stepsPreferences = FakeStepsPreferences()
    private val weather = FakeWeatherPreferences()
    private val zoneAtStart: TimeZone = TimeZone.getDefault()

    @After
    fun restoreZone() {
        TimeZone.setDefault(zoneAtStart)
    }

    private val companions = FakeCompanionBatteries()

    private fun viewModel() =
        GlanceViewModel(
            clock,
            slots,
            launcher,
            calendarAccess,
            doNotDisturb,
            mediaVisibility,
            preferences,
            FakeNextCalendarSource(),
            battery,
            bluetooth,
            bluetoothPreferences,
            companions,
            stepsSource,
            stepsPreferences,
            weather,
        )

    private fun moment(year: Int, month: Int, day: Int, hour: Int, minute: Int): Long =
        Calendar.getInstance().apply {
            clear()
            set(year, month, day, hour, minute)
        }.timeInMillis

    private fun setHourFormat(value: String) {
        Settings.System.putString(context.contentResolver, Settings.System.TIME_12_24, value)
    }

    @Test
    fun theClockAndTheDateComeFromTheWallClock() {
        clock.moment = moment(2026, Calendar.DECEMBER, 12, 14, 30)

        val state = viewModel().uiState.value

        assertEquals("14:30", state.clock)
        assertEquals("Sat 12 Dec", state.date)
        assertNull(state.slot)
    }

    @Test
    fun theClockAndTheDateAreReadAgainOnEveryTick() {
        clock.moment = moment(2026, Calendar.DECEMBER, 12, 14, 30)
        val viewModel = viewModel()

        clock.moment = moment(2026, Calendar.DECEMBER, 13, 9, 5)
        clock.tick()

        assertEquals("09:05", viewModel.uiState.value.clock)
        assertEquals("Sun 13 Dec", viewModel.uiState.value.date)
    }

    @Test
    fun theClockFollowsTheTwelveAndTwentyFourHourSetting() {
        clock.moment = moment(2026, Calendar.DECEMBER, 12, 14, 30)
        setHourFormat("24")
        val viewModel = viewModel()
        assertEquals("14:30", viewModel.uiState.value.clock)

        setHourFormat("12")
        clock.tick()

        val twelveHour = viewModel.uiState.value.clock
        assertTrue("reads $twelveHour", twelveHour.startsWith("2:30"))
        assertTrue("reads $twelveHour", twelveHour.contains("PM", ignoreCase = true))
    }

    @Test
    @Config(qualifiers = "cs-rCZ")
    fun theDateFollowsTheCzechLocale() {
        clock.moment = moment(2026, Calendar.DECEMBER, 12, 14, 30)

        val state = viewModel().uiState.value

        assertEquals("14:30", state.clock)
        assertEquals("so 12. 12.", state.date)
    }

    @Test
    fun aNewTimeZoneMovesTheClock() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
        clock.moment = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(2026, Calendar.DECEMBER, 12, 12, 0)
        }.timeInMillis
        val viewModel = viewModel()
        assertEquals("12:00", viewModel.uiState.value.clock)

        TimeZone.setDefault(TimeZone.getTimeZone("Europe/Prague"))
        clock.tick()

        assertEquals("13:00", viewModel.uiState.value.clock)
    }

    @Test
    fun theSlotIsReadAtTheMomentTheHeaderShows() {
        clock.moment = moment(2026, Calendar.DECEMBER, 12, 14, 30)
        slots.slot = GlanceSlot.Alarm(time = "07:00")

        val state = viewModel().uiState.value

        assertEquals(GlanceSlot.Alarm(time = "07:00"), state.slot)
        assertEquals(clock.moment, slots.seenAt)
    }

    @Test
    fun aSlotThatAppearsOrGoesShowsOnTheNextUpdate() {
        slots.slot = null
        val viewModel = viewModel()
        assertNull(viewModel.uiState.value.slot)

        slots.slot = GlanceSlot.Battery(percent = 68, kind = GlanceSlot.Battery.Kind.Charging)
        clock.tick()
        assertEquals(
            GlanceSlot.Battery(percent = 68, kind = GlanceSlot.Battery.Kind.Charging),
            viewModel.uiState.value.slot,
        )

        slots.slot = null
        clock.tick()
        assertNull(viewModel.uiState.value.slot)
    }

    @Test
    fun doNotDisturbShowsInTheStateAndFollowsTheSystem() {
        val viewModel = viewModel()
        assertFalse(viewModel.uiState.value.doNotDisturbOn)

        doNotDisturb.setOn(true)

        assertTrue(viewModel.uiState.value.doNotDisturbOn)

        doNotDisturb.setOn(false)

        assertFalse(viewModel.uiState.value.doNotDisturbOn)
    }

    @Test
    fun aShownMediaCardOffersTheToggleShown() {
        mediaVisibility.setShown(true)

        val state = viewModel().uiState.value

        assertTrue(state.mediaControlsAvailable)
        assertFalse(state.mediaControlsHidden)
    }

    @Test
    fun togglingHidesThenShowsTheMediaCard() {
        mediaVisibility.setShown(true)
        val viewModel = viewModel()

        viewModel.onEvent(GlanceEvent.MediaVisibilityToggled)
        mediaVisibility.setShown(false)

        var state = viewModel.uiState.value
        assertEquals(listOf("hide"), mediaVisibility.calls)
        assertTrue(state.mediaControlsAvailable)
        assertTrue(state.mediaControlsHidden)

        viewModel.onEvent(GlanceEvent.MediaVisibilityToggled)

        state = viewModel.uiState.value
        assertEquals(listOf("hide", "show"), mediaVisibility.calls)
        assertFalse(state.mediaControlsHidden)
    }

    @Test
    fun aMediaCardThatShowsAgainClearsTheHiddenState() {
        mediaVisibility.setShown(true)
        val viewModel = viewModel()
        viewModel.onEvent(GlanceEvent.MediaVisibilityToggled)
        mediaVisibility.setShown(false)

        mediaVisibility.setShown(true)

        val state = viewModel().uiState.value
        assertTrue(state.mediaControlsAvailable)
        assertFalse(state.mediaControlsHidden)
    }

    @Test
    fun togglingWithNoMediaAsksForNothing() {
        val viewModel = viewModel()

        viewModel.onEvent(GlanceEvent.MediaVisibilityToggled)

        assertEquals(emptyList<String>(), mediaVisibility.calls)
        assertFalse(viewModel.uiState.value.mediaControlsAvailable)
    }

    @Test
    fun tappingTheClockAsksForTheClockApp() {
        viewModel().onEvent(GlanceEvent.ClockTapped)

        assertEquals(listOf(FakeGlanceLauncher.TAP), launcher.opened)
        assertEquals(listOf(GlanceTapAction.OpenClockApp), launcher.taps)
    }

    @Test
    fun tappingTheClockRunsTheConfiguredAction() {
        val preferences = FakeMutableGlancePreferences(clockTapAction = GlanceTapAction.OpenApp("dev.example"))
        val viewModel = GlanceViewModel(
            clock,
            slots,
            launcher,
            calendarAccess,
            doNotDisturb,
            mediaVisibility,
            preferences,
            FakeNextCalendarSource(),
            battery,
            FakeBluetoothGlanceSource(),
            FakeMutableBluetoothGlancePreferences(),
            companions,
            stepsSource,
            stepsPreferences,
            weather,
        )

        viewModel.onEvent(GlanceEvent.ClockTapped)

        assertEquals(listOf(GlanceTapAction.OpenApp("dev.example")), launcher.taps)
        assertEquals(listOf(GlanceTapAction.ClockDefault), launcher.fallbacks)
        assertEquals(GlanceTapAction.OpenApp("dev.example"), viewModel.uiState.value.clockTapAction)
    }

    @Test
    fun tappingTheDateFallsBackToTheCalendarDefault() {
        viewModel().onEvent(GlanceEvent.DateTapped)

        assertEquals(listOf(GlanceTapAction.DateDefault), launcher.fallbacks)
    }

    @Test
    fun tappingTheBatteryPercentOpensTheBatterySettings() {
        viewModel().onEvent(GlanceEvent.BatteryTapped)

        assertEquals(listOf(FakeGlanceLauncher.BATTERY), launcher.opened)
    }

    @Test
    fun tappingTheBluetoothLineOpensTheBluetoothSettings() {
        viewModel().onEvent(GlanceEvent.BluetoothTapped)

        assertEquals(listOf(FakeGlanceLauncher.BLUETOOTH), launcher.opened)
    }

    @Test
    fun turningTheBluetoothDeviceOnWithoutAccessAsksAtOnce() {
        bluetooth.granted = false
        val viewModel = viewModel()

        viewModel.onEvent(GlanceEvent.BluetoothEnabledChanged(true))

        assertTrue(viewModel.uiState.value.bluetoothPermissionToAsk)
        assertTrue(viewModel.uiState.value.bluetoothAccessNeeded)
    }

    @Test
    fun accessDeniedForGoodOpensTheAppInfoInsteadOfAsking() {
        bluetooth.granted = false
        val viewModel = viewModel()
        viewModel.onEvent(GlanceEvent.BluetoothEnabledChanged(true))
        viewModel.onEvent(GlanceEvent.BluetoothPermissionAnswered(granted = false, canAskAgain = false))
        assertEquals(BluetoothAccess.Blocked, viewModel.uiState.value.bluetooth.access)

        viewModel.onEvent(GlanceEvent.BluetoothAccessRequested)

        assertEquals(listOf(FakeGlanceLauncher.APP_INFO), launcher.opened)
        assertFalse(viewModel.uiState.value.bluetoothPermissionToAsk)
    }

    @Test
    fun askingWithNoDialogLeftOpensTheAppInfoAtOnce() {
        bluetooth.granted = false
        val viewModel = viewModel()
        viewModel.onEvent(GlanceEvent.BluetoothAccessRequested)

        viewModel.onEvent(
            GlanceEvent.BluetoothPermissionAnswered(granted = false, canAskAgain = false, dialogShown = false),
        )

        assertEquals(listOf(FakeGlanceLauncher.APP_INFO), launcher.opened)
    }

    @Test
    fun comingBackWithAccessClearsTheBlockAndStartsReading() {
        bluetooth.granted = false
        val viewModel = viewModel()
        viewModel.onEvent(GlanceEvent.BluetoothEnabledChanged(true))
        viewModel.onEvent(GlanceEvent.BluetoothPermissionAnswered(granted = false, canAskAgain = false))

        bluetooth.granted = true
        viewModel.onEvent(GlanceEvent.Resumed)

        assertEquals(BluetoothAccess.Granted, viewModel.uiState.value.bluetooth.access)
        assertEquals(1, bluetooth.starts)
    }

    @Test
    fun leavingHomeStopsListeningToBluetooth() {
        val viewModel = viewModel()
        viewModel.onEvent(GlanceEvent.BluetoothEnabledChanged(true))
        viewModel.onEvent(GlanceEvent.Resumed)
        val before = bluetooth.stops

        viewModel.onEvent(GlanceEvent.Stopped)

        assertEquals(before + 1, bluetooth.stops)
    }

    @Test
    fun aConnectedDeviceIsShownBesideTheBatterySaver() {
        slots.slot = GlanceSlot.Battery(percent = 99, kind = GlanceSlot.Battery.Kind.Saver)
        val viewModel = viewModel()
        viewModel.onEvent(GlanceEvent.BluetoothEnabledChanged(true))
        bluetooth.setDevices(listOf(BluetoothDeviceSnapshot("AA:BB", "Buds", 0, 0, batteryPercent = 80)))

        val state = viewModel.uiState.value

        assertEquals(GlanceSlot.Battery(percent = 99, kind = GlanceSlot.Battery.Kind.Saver), state.slot)
        assertEquals(80, state.bluetoothDevice?.batteryPercent)
    }

    @Test
    fun aBandThatOnlyItsCompanionAppKnowsIsShownAndCanBeNamed() = runTest {
        bluetoothPreferences.setEnabled(true)
        val viewModel = viewModel()
        companions.levels.value = listOf(CompanionBattery("HUAWEI Band 10-1A2", 80))
        runCurrent()

        val band = viewModel.uiState.value.bluetooth.devices.single()
        viewModel.onEvent(GlanceEvent.BluetoothDevicePinned(band.address))
        viewModel.onEvent(
            GlanceEvent.BluetoothOverrideSaved(band.address, BluetoothDeviceOverride(alias = "Moje hodinky")),
        )
        runCurrent()

        assertEquals("Moje hodinky", viewModel.uiState.value.bluetoothDevice?.displayName)
        assertEquals(80, viewModel.uiState.value.bluetoothDevice?.batteryPercent)

        companions.levels.value = emptyList()
        runCurrent()
        assertNull(viewModel.uiState.value.bluetoothDevice)
    }

    @Test
    fun aBandTakesItsBatteryFromItsCompanionApp() = runTest {
        bluetoothPreferences.setEnabled(true)
        bluetooth.setDevices(listOf(BluetoothDeviceSnapshot("AA:BB", "HUAWEI Band 10-1A2", 0, 0)))
        val viewModel = viewModel()

        companions.levels.value = listOf(CompanionBattery("HUAWEI Band 10-1A2", 80))
        runCurrent()

        assertEquals(80, viewModel.uiState.value.bluetoothDevice?.batteryPercent)
        assertEquals(80, viewModel.uiState.value.bluetooth.devices.single().batteryPercent)
    }

    @Test
    fun tappingTheMoonOpensDoNotDisturb() {
        viewModel().onEvent(GlanceEvent.DoNotDisturbTapped)

        assertEquals(listOf(FakeGlanceLauncher.DO_NOT_DISTURB), launcher.opened)
    }

    @Test
    fun aHeaderLongPressOpensAndDismissesTheMenu() {
        val viewModel = viewModel()

        viewModel.onEvent(GlanceEvent.HeaderLongPressed)
        assertTrue(viewModel.uiState.value.menuOpen)

        viewModel.onEvent(GlanceEvent.MenuDismissed)
        assertFalse(viewModel.uiState.value.menuOpen)
    }

    @Test
    fun menuSwitchesWriteThroughPreferences() = runTest {
        val viewModel = viewModel()

        viewModel.onEvent(GlanceEvent.NextEventChanged(true))
        viewModel.onEvent(GlanceEvent.BatteryPercentageChanged(true))

        assertTrue(preferences.nextEvent)
        assertTrue(viewModel.uiState.value.batteryPercentage)
        assertEquals(BatteryMode.Always, preferences.batteryMode)
    }

    @Test
    fun turningOnTheNextEventAsksForTheCalendarWhenItIsNotGranted() {
        calendarAccess.grantedState = false
        val viewModel = viewModel()

        viewModel.onEvent(GlanceEvent.NextEventChanged(true))

        assertTrue(viewModel.uiState.value.calendarPermissionToAsk)
    }

    @Test
    fun turningOnTheNextEventAsksForNothingWhenTheCalendarIsGranted() {
        calendarAccess.grantedState = true
        val viewModel = viewModel()

        viewModel.onEvent(GlanceEvent.NextEventChanged(true))

        assertFalse(viewModel.uiState.value.calendarPermissionToAsk)
    }

    @Test
    fun theClockIsNotWatchedWhileHomeIsStoppedAndIsReadAgainOnResume() {
        clock.moment = moment(2026, Calendar.DECEMBER, 12, 14, 30)
        val viewModel = viewModel()
        val before = viewModel.uiState.value.clock

        viewModel.onEvent(GlanceEvent.Stopped)
        clock.moment = moment(2026, Calendar.DECEMBER, 12, 15, 45)
        clock.tick()
        assertEquals(before, viewModel.uiState.value.clock)

        viewModel.onEvent(GlanceEvent.Resumed)
        assertTrue(viewModel.uiState.value.clock != before)
    }

    @Test
    fun tappingTheDateAsksForTheCalendarAtToday() {
        clock.moment = moment(2026, Calendar.DECEMBER, 12, 14, 30)

        viewModel().onEvent(GlanceEvent.DateTapped)

        assertEquals(listOf(FakeGlanceLauncher.TAP), launcher.opened)
        assertEquals(listOf(GlanceTapAction.OpenCalendar), launcher.taps)
        assertEquals(clock.moment, launcher.tapAt)
    }

    @Test
    fun tappingTheSlotAsksForWhatItShows() {
        slots.slot = GlanceSlot.Alarm(time = "07:00")

        viewModel().onEvent(GlanceEvent.SlotTapped)

        assertEquals(listOf(FakeGlanceLauncher.SLOT), launcher.opened)
        assertEquals(GlanceSlot.Alarm(time = "07:00"), launcher.slotOpened)
    }

    @Test
    fun tappingACollapsedSlotAsksForNothing() {
        slots.slot = null

        viewModel().onEvent(GlanceEvent.SlotTapped)

        assertEquals(emptyList<String>(), launcher.opened)
    }

    @Test
    fun tappingTheCalendarPromptAsksTheScreenForThePermission() {
        slots.slot = GlanceSlot.CalendarPrompt
        val viewModel = viewModel()

        viewModel.onEvent(GlanceEvent.SlotTapped)

        assertTrue(viewModel.uiState.value.calendarPermissionToAsk)
        assertEquals(emptyList<String>(), launcher.opened)
    }

    @Test
    fun denyingTheCalendarPermissionHidesThePrompt() {
        slots.slot = GlanceSlot.CalendarPrompt
        val viewModel = viewModel()
        viewModel.onEvent(GlanceEvent.SlotTapped)

        viewModel.onEvent(GlanceEvent.CalendarPermissionAnswered(granted = false))

        assertTrue(calendarAccess.dismissed)
        assertFalse(viewModel.uiState.value.calendarPermissionToAsk)
    }

    @Test
    fun grantingTheCalendarPermissionRereadsTheSlot() {
        slots.slot = GlanceSlot.CalendarPrompt
        val viewModel = viewModel()
        calendarAccess.grantedState = true
        slots.slot = GlanceSlot.CalendarEvent(
            title = "Dentist",
            timeText = "in 25 minutes",
            beginMillis = 1L,
            endMillis = 2L,
            eventId = 7L,
        )

        viewModel.onEvent(GlanceEvent.CalendarPermissionAnswered(granted = true))

        assertFalse(calendarAccess.dismissed)
        assertEquals(1, calendarAccess.refreshes)
        assertEquals("Dentist", (viewModel.uiState.value.slot as GlanceSlot.CalendarEvent).title)
        assertFalse(viewModel.uiState.value.calendarPermissionToAsk)
    }

    @Test
    fun resumingRereadsTheCalendarPermission() {
        val viewModel = viewModel()

        viewModel.onEvent(GlanceEvent.Resumed)

        assertEquals(1, calendarAccess.refreshes)
    }

    @Test
    fun theDateChangesWithTheDayNotJustTheTime() {
        clock.moment = moment(2026, Calendar.DECEMBER, 12, 23, 59)
        val viewModel = viewModel()
        val before = viewModel.uiState.value.date

        clock.moment = moment(2026, Calendar.DECEMBER, 13, 0, 0)
        clock.tick()

        assertNotEquals(before, viewModel.uiState.value.date)
    }

    @Test
    fun freshWeatherShowsAndATapOpensTheProvider() = runTest {
        val now = clock.nowMillis()
        preferences.setWeather(true)
        weather.setEnabled(true)
        weather.setProviderPackage("org.example.weather")
        weather.cache(
            WeatherSnapshot(
                timestampEpochMs = now,
                temperatureC = 8.0,
                condition = WeatherCondition.Rain,
                locationLabel = "Klatovy",
                tempMinC = null,
                tempMaxC = null,
                precipProbabilityPercent = null,
            ),
            "org.example.weather",
        )

        val viewModel = viewModel()

        assertEquals(8.0, viewModel.uiState.value.weather?.temperatureC)
        viewModel.onEvent(GlanceEvent.WeatherTapped)
        assertEquals(listOf(FakeGlanceLauncher.WEATHER), launcher.opened)
        assertEquals("org.example.weather", launcher.weatherPackage)
    }

    @Test
    fun staleWeatherStaysHidden() = runTest {
        val now = clock.nowMillis()
        preferences.setWeather(true)
        weather.setEnabled(true)
        weather.cache(
            WeatherSnapshot(
                timestampEpochMs = now - 3L * 60L * 60L * 1000L - 1L,
                temperatureC = 8.0,
                condition = WeatherCondition.Clear,
                locationLabel = null,
                tempMinC = null,
                tempMaxC = null,
                precipProbabilityPercent = null,
            ),
            null,
        )

        val viewModel = viewModel()

        assertNull(viewModel.uiState.value.weather)
    }

    @Test
    fun turningWeatherOnFromTheMenuEnablesTheSwitch() = runTest {
        val viewModel = viewModel()

        viewModel.onEvent(GlanceEvent.WeatherEnabledChanged(true))

        assertTrue(preferences.weather)
        assertTrue(weather.state.enabled)
        assertTrue(viewModel.uiState.value.weatherSettings.enabled)
        viewModel.onEvent(GlanceEvent.WeatherUnitChanged(WeatherUnit.Fahrenheit))
        assertEquals(WeatherUnit.Fahrenheit, viewModel.uiState.value.weatherUnit)
    }
}
