package dev.sebesta.dastlauncher.feature.glance

import android.app.AlarmManager
import android.app.Application
import android.app.PendingIntent
import android.content.ComponentName
import android.content.Intent
import android.content.IntentFilter
import android.provider.AlarmClock
import android.provider.CalendarContract
import android.provider.Settings
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
internal class AndroidGlanceLauncherTest {
    private val application: Application = ApplicationProvider.getApplicationContext()
    private val packages = shadowOf(application.packageManager)
    private val launcher = AndroidGlanceLauncher(application, GlanceIntents())
    private val event = GlanceSlot.CalendarEvent("Dentist", "16:30", beginMillis = 1L, endMillis = 2L, eventId = 7L)

    @Before
    fun onlyInstalledActivitiesStart() = shadowOf(application).checkActivities(true)

    private fun install(name: String, action: String, build: IntentFilter.() -> Unit = {}) {
        val component = ComponentName("dev.example.$name", "dev.example.$name.Main")
        packages.addActivityIfNotPresent(component)
        packages.addIntentFilterForActivity(
            component,
            IntentFilter(action).apply {
                addCategory(Intent.CATEGORY_DEFAULT)
                build()
            },
        )
    }

    private fun installApp(name: String) = install(name, Intent.ACTION_MAIN) { addCategory(Intent.CATEGORY_LAUNCHER) }

    private fun installSettings() = install("settings", Settings.ACTION_SETTINGS)

    private fun installCalendarView() = install("calendar", Intent.ACTION_VIEW) {
        addDataScheme("content")
        addDataAuthority(CalendarContract.AUTHORITY, null)
    }

    private fun started(): Intent? = shadowOf(application).nextStartedActivity

    private fun startedAction(): String? = started()?.action

    @Test
    fun theClockOpensTheAlarmsAndWithoutThemTheTimers() {
        install("timers", AlarmClock.ACTION_SHOW_TIMERS)
        launcher.openTap(GlanceTapAction.OpenClockApp, GlanceTapAction.ClockDefault, NOW)
        assertEquals(AlarmClock.ACTION_SHOW_TIMERS, startedAction())

        install("clock", AlarmClock.ACTION_SHOW_ALARMS)
        launcher.openTap(GlanceTapAction.OpenClockApp, GlanceTapAction.ClockDefault, NOW)
        assertEquals(AlarmClock.ACTION_SHOW_ALARMS, startedAction())
    }

    @Test
    fun aChosenClockAppThatIsGoneFallsBackToTheClock() {
        install("clock", AlarmClock.ACTION_SHOW_ALARMS)
        val chosen = GlanceTapAction.OpenApp("dev.example.chosen")
        launcher.openTap(chosen, GlanceTapAction.ClockDefault, NOW)
        assertEquals(AlarmClock.ACTION_SHOW_ALARMS, startedAction())

        installApp("chosen")
        launcher.openTap(chosen, GlanceTapAction.ClockDefault, NOW)
        assertEquals("dev.example.chosen", started()?.`package`)
    }

    @Test
    fun theDateOpensTodayInTheCalendar() {
        installCalendarView()

        launcher.openTap(GlanceTapAction.OpenCalendar, GlanceTapAction.DateDefault, NOW)

        assertEquals("content://com.android.calendar/time/$NOW", started()?.dataString)
    }

    @Test
    fun anEventOpensItselfAndWithoutAViewerTheCalendarApp() {
        install("calendar", Intent.ACTION_MAIN) {
            addCategory(Intent.CATEGORY_LAUNCHER)
            addCategory(Intent.CATEGORY_APP_CALENDAR)
        }
        launcher.openSlot(event)
        assertTrue(started()?.selector?.categories.orEmpty().contains(Intent.CATEGORY_APP_CALENDAR))

        installCalendarView()
        launcher.openSlot(event)
        assertEquals("content://com.android.calendar/events/7", started()?.dataString)
    }

    @Test
    fun theAlarmOpensItsOwnScreenAndWithoutOneTheAlarmList() {
        install("clock", AlarmClock.ACTION_SHOW_ALARMS)
        launcher.openSlot(GlanceSlot.Alarm("07:00"))
        assertEquals(AlarmClock.ACTION_SHOW_ALARMS, startedAction())

        install("alarm", SHOW_ALARM)
        val show = PendingIntent.getActivity(application, 0, Intent(SHOW_ALARM), PendingIntent.FLAG_IMMUTABLE)
        application.getSystemService(AlarmManager::class.java)
            .setAlarmClock(AlarmManager.AlarmClockInfo(System.currentTimeMillis() + HOUR_MILLIS, show), show)
        launcher.openSlot(GlanceSlot.Alarm("07:00"))
        assertEquals(SHOW_ALARM, startedAction())
    }

    @Test
    fun theBatteryOpensItsUsageAndWithoutItTheSettings() {
        installSettings()
        launcher.openBattery()
        assertEquals(Settings.ACTION_SETTINGS, startedAction())

        install("battery", Intent.ACTION_POWER_USAGE_SUMMARY)
        launcher.openSlot(GlanceSlot.Battery(68, GlanceSlot.Battery.Kind.Charging))
        assertEquals(Intent.ACTION_POWER_USAGE_SUMMARY, startedAction())
    }

    @Test
    fun bluetoothOpensItsSettingsAndWithoutThemTheSettings() {
        installSettings()
        launcher.openBluetooth()
        assertEquals(Settings.ACTION_SETTINGS, startedAction())

        install("bluetooth", Settings.ACTION_BLUETOOTH_SETTINGS)
        launcher.openBluetooth()
        assertEquals(Settings.ACTION_BLUETOOTH_SETTINGS, startedAction())
    }

    @Test
    fun doNotDisturbFallsBackToTheSoundSettings() {
        install("sound", Settings.ACTION_SOUND_SETTINGS)

        launcher.openDoNotDisturb()

        assertEquals(Settings.ACTION_SOUND_SETTINGS, startedAction())
    }

    @Test
    fun stepsOpenTheAppTheyComeFrom() {
        installApp("fitness")
        install("health", HEALTH_CONNECT)

        launcher.openSteps("dev.example.fitness")

        assertEquals(ComponentName("dev.example.fitness", "dev.example.fitness.Main"), started()?.component)
    }

    @Test
    fun stepsWithoutAnAppOpenHealthConnectAndWithoutItTheSettings() {
        installSettings()
        launcher.openSteps("dev.example.gone")
        assertEquals(Settings.ACTION_SETTINGS, startedAction())

        install("health", HEALTH_CONNECT)
        launcher.openSteps(null)
        assertEquals(HEALTH_CONNECT, startedAction())
    }

    @Test
    fun weatherOpensTheProviderThroughItsLauncherEntry() {
        val provider = ComponentName("dev.example.weather", "dev.example.weather.Main")
        packages.addActivityIfNotPresent(provider)
        packages.addIntentFilterForActivity(
            provider,
            IntentFilter(Intent.ACTION_MAIN).apply { addCategory(Intent.CATEGORY_LAUNCHER) },
        )

        launcher.openWeather("dev.example.weather")

        assertEquals(provider, started()?.component)
    }

    @Test
    fun weatherWithoutAKnownSenderOpensTheSystemWeatherApp() {
        install("weather", Intent.ACTION_MAIN) {
            addCategory(Intent.CATEGORY_LAUNCHER)
            addCategory(Intent.CATEGORY_APP_WEATHER)
        }

        launcher.openWeather(null)

        assertTrue(started()?.selector?.categories.orEmpty().contains(Intent.CATEGORY_APP_WEATHER))
    }

    @Test
    fun weatherFallsBackToAProviderThatDoesNotDeclareItself() {
        val quickWeather = ComponentName("com.ominous.quickweather", "com.ominous.quickweather.Main")
        packages.addActivityIfNotPresent(quickWeather)
        packages.addIntentFilterForActivity(
            quickWeather,
            IntentFilter(Intent.ACTION_MAIN).apply { addCategory(Intent.CATEGORY_LAUNCHER) },
        )

        launcher.openWeather(null)

        assertEquals(quickWeather, started()?.component)
    }

    @Test
    fun aPhoneWithNothingToOpenStaysOnHome() {
        launcher.openTap(GlanceTapAction.OpenClockApp, GlanceTapAction.ClockDefault, NOW)
        launcher.openTap(GlanceTapAction.OpenCalendar, GlanceTapAction.DateDefault, NOW)
        launcher.openSlot(event)
        launcher.openSlot(GlanceSlot.Alarm("07:00"))
        launcher.openBattery()
        launcher.openBluetooth()
        launcher.openDoNotDisturb()
        launcher.openSteps(null)
        launcher.openWeather(null)
        launcher.openWeather("dev.example.gone")

        assertNull(started())
    }

    private companion object {
        const val NOW = 1_767_225_600_000L
        const val HOUR_MILLIS = 3_600_000L
        const val SHOW_ALARM = "dev.example.SHOW_ALARM"
        const val HEALTH_CONNECT = "android.health.connect.action.HEALTH_HOME_SETTINGS"
    }
}
