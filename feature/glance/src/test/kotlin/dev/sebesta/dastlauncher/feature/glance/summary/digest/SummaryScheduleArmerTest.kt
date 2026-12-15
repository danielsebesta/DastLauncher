package dev.sebesta.dastlauncher.feature.glance.summary.digest

import android.content.Context
import android.content.Intent
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.data.settings.SummarySchedule
import dev.sebesta.dastlauncher.data.settings.SummaryTime
import dev.sebesta.dastlauncher.feature.glance.summary.FakeDigestClock
import dev.sebesta.dastlauncher.feature.glance.summary.FakeSettingsRepository
import dev.sebesta.dastlauncher.feature.glance.summary.FakeSummaryAlarms
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime

/**
 * The alarm's lifecycle without a boot receiver: the launcher is the home app, so its process — and this armer —
 * starts at boot and on every later start, which is what re-arms the alarm after a reboot or an update.
 */
@RunWith(RobolectricTestRunner::class)
internal class SummaryScheduleArmerTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val settings = FakeSettingsRepository()
    private val alarms = FakeSummaryAlarms()
    private val clock = FakeDigestClock(ZonedDateTime.of(2026, 12, 12, 7, 0, 0, 0, ZoneOffset.UTC))
    private val scheduler = SummaryScheduler(alarms, clock)
    private val armer = SummaryScheduleArmer(settings, scheduler, context)

    @Test
    fun `starting the process arms the stored schedule`() = runTest {
        settings.store(SummarySchedule(enabled = true, times = listOf(SummaryTime(8, 0))))

        armer.start(backgroundScope)
        testScheduler.runCurrent()

        assertEquals(Instant.parse("2026-12-12T08:00:00Z").toEpochMilli(), alarms.armedAtMillis)
    }

    @Test
    fun `starting the process cancels a stale alarm while the schedule is off`() = runTest {
        alarms.armedAtMillis = 1_800_000_000_000L

        armer.start(backgroundScope)
        testScheduler.runCurrent()

        assertNull(alarms.armedAtMillis)
        assertEquals(1, alarms.cancels)
    }

    @Test
    fun `a time change re-arms at the new wall-clock time`() = runTest {
        val schedule = SummarySchedule(enabled = true, times = listOf(SummaryTime(8, 0)))
        settings.store(schedule)
        armer.start(backgroundScope)
        testScheduler.runCurrent()
        assertEquals(Instant.parse("2026-12-12T08:00:00Z").toEpochMilli(), alarms.armedAtMillis)

        // The user sets the clock forward past the armed time; the broadcast re-arms for the next occurrence.
        clock.at = ZonedDateTime.of(2026, 12, 12, 12, 0, 0, 0, ZoneOffset.UTC)
        context.sendBroadcast(Intent(Intent.ACTION_TIME_CHANGED))
        shadowOf(Looper.getMainLooper()).idle()
        testScheduler.runCurrent()

        assertEquals(Instant.parse("2026-12-13T08:00:00Z").toEpochMilli(), alarms.armedAtMillis)
    }

    @Test
    fun `a zone change re-arms at the new zone's wall-clock time`() = runTest {
        val schedule = SummarySchedule(enabled = true, times = listOf(SummaryTime(8, 0)))
        settings.store(schedule)
        armer.start(backgroundScope)
        testScheduler.runCurrent()

        clock.at = clock.at.withZoneSameInstant(ZoneId.of("Pacific/Auckland"))
        context.sendBroadcast(Intent(Intent.ACTION_TIMEZONE_CHANGED))
        shadowOf(Looper.getMainLooper()).idle()
        testScheduler.runCurrent()

        assertEquals(Instant.parse("2026-12-12T19:00:00Z").toEpochMilli(), alarms.armedAtMillis)
    }
}
