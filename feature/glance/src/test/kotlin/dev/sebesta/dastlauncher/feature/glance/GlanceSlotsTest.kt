package dev.sebesta.dastlauncher.feature.glance

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.feature.glance.domain.BatteryMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar
import kotlin.time.Duration.Companion.hours

/** The adaptive slot's rules and their order (glance spec 2.3), with the alarm and the battery faked. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "en-rGB")
internal class GlanceSlotsTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val clock = FakeGlanceClock(GlanceTimeText(context))
    private val alarm = FakeNextAlarmSource()
    private val battery = FakeBatterySource()
    private val preferences = FakeMutableGlancePreferences()

    private val now = Calendar.getInstance().apply {
        clear()
        set(2026, Calendar.DECEMBER, 12, 3, 0)
    }.timeInMillis

    private fun slots(): GlanceSlots = DeviceGlanceSlots(
        listOf(NextAlarmSlotRule(clock, alarm), BatterySlotRule(battery, preferences)),
    )

    private val fourHoursAway get() = now + 4.hours.inWholeMilliseconds

    @Test
    fun anAlarmWithinTwelveHoursShowsItsTime() {
        alarm.trigger = fourHoursAway

        assertEquals(GlanceSlot.Alarm(time = "07:00"), slots().slotAt(now))
    }

    @Test
    fun anAlarmEighteenHoursAwayIsLeftForTomorrow() {
        alarm.trigger = now + 18.hours.inWholeMilliseconds

        assertNull(slots().slotAt(now))
    }

    @Test
    fun anAlarmThatAlreadyWentDoesNotShow() {
        alarm.trigger = now - 1.hours.inWholeMilliseconds

        assertNull(slots().slotAt(now))
    }

    @Test
    fun chargingShowsTheCharge() {
        battery.snapshot = BatterySnapshot(percent = 68, isCharging = true, isPowerSave = false)

        assertEquals(GlanceSlot.Battery(percent = 68, kind = GlanceSlot.Battery.Kind.Charging), slots().slotAt(now))
    }

    @Test
    fun aLowBatteryAsksForAttention() {
        battery.snapshot = BatterySnapshot(percent = 15, isCharging = false, isPowerSave = false)

        assertEquals(GlanceSlot.Battery(percent = 15, kind = GlanceSlot.Battery.Kind.Low), slots().slotAt(now))
    }

    @Test
    fun batterySaverShowsWhenTheBatteryIsOtherwiseFine() {
        battery.snapshot = BatterySnapshot(percent = 34, isCharging = false, isPowerSave = true)

        assertEquals(GlanceSlot.Battery(percent = 34, kind = GlanceSlot.Battery.Kind.Saver), slots().slotAt(now))
    }

    @Test
    fun aHealthyBatteryAtRestCollapsesTheSlot() {
        battery.snapshot = BatterySnapshot(percent = 80, isCharging = false, isPowerSave = false)

        assertNull(slots().slotAt(now))
    }

    @Test
    fun alwaysModeShowsACalmPercentWhenNothingElseApplies() {
        val always = FakeMutableGlancePreferences(batteryMode = BatteryMode.Always)
        battery.snapshot = BatterySnapshot(percent = 80, isCharging = false, isPowerSave = false)

        assertEquals(
            GlanceSlot.Battery(percent = 80, kind = GlanceSlot.Battery.Kind.Percent),
            DeviceGlanceSlots(listOf(BatterySlotRule(battery, always))).slotAt(now),
        )
    }

    @Test
    fun noBatteryReadingCollapsesTheSlot() {
        assertNull(slots().slotAt(now))
    }

    @Test
    fun theAlarmOutranksTheBattery() {
        alarm.trigger = fourHoursAway
        battery.snapshot = BatterySnapshot(percent = 68, isCharging = true, isPowerSave = false)

        assertEquals(GlanceSlot.Alarm(time = "07:00"), slots().slotAt(now))
    }
}
