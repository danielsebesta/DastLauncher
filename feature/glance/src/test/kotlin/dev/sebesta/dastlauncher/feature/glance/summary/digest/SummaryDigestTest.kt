package dev.sebesta.dastlauncher.feature.glance.summary.digest

import dev.sebesta.dastlauncher.data.settings.SummarySchedule
import dev.sebesta.dastlauncher.data.settings.SummaryTime
import dev.sebesta.dastlauncher.feature.glance.summary.FakeAppIndexRepository
import dev.sebesta.dastlauncher.feature.glance.summary.FakeDigestClock
import dev.sebesta.dastlauncher.feature.glance.summary.FakeRowNotificationsSource
import dev.sebesta.dastlauncher.feature.glance.summary.FakeSettingsRepository
import dev.sebesta.dastlauncher.feature.glance.summary.FakeSummaryAlarms
import dev.sebesta.dastlauncher.feature.glance.summary.FakeSummaryNotifier
import dev.sebesta.dastlauncher.feature.glance.summary.SENTINEL_KEY
import dev.sebesta.dastlauncher.feature.glance.summary.SENTINEL_TITLE
import dev.sebesta.dastlauncher.feature.glance.summary.appEntry
import dev.sebesta.dastlauncher.feature.glance.summary.entry
import dev.sebesta.dastlauncher.feature.glance.summary.indexOf
import dev.sebesta.dastlauncher.feature.glance.summary.sheet
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.ZoneOffset
import java.time.ZonedDateTime

/** What the alarm does when it fires: count, post once, arm the next time. */
class SummaryDigestTest {
    private val chat = appEntry("dev.example.chat", "Chat")
    private val mail = appEntry("dev.example.mail", "Mail")
    private val settings = FakeSettingsRepository()
    private val notifications = FakeRowNotificationsSource()
    private val appIndex = FakeAppIndexRepository(indexOf(chat, mail))
    private val alarms = FakeSummaryAlarms()
    private val clock = FakeDigestClock(ZonedDateTime.of(2026, 12, 12, 7, 0, 0, 0, ZoneOffset.UTC))
    private val scheduler = SummaryScheduler(alarms, clock)
    private val notifier = FakeSummaryNotifier()
    private val digest = SummaryDigest(settings, notifications, appIndex, scheduler, notifier)

    @Test
    fun `it posts how many notifications are waiting and from how many apps`() = runTest {
        settings.store(SummarySchedule(enabled = true, times = listOf(SummaryTime(8, 0))))
        notifications.show(
            sheet(chat.id.packageName, listOf(entry("a", 3), entry("b", 2), entry("c", 1))),
            sheet(mail.id.packageName, listOf(entry("m", 1))),
        )

        digest.fire()

        assertEquals(listOf(DigestCounts(notifications = 4, apps = 2)), notifier.posted)
        assertEquals(Instant.parse("2026-12-12T08:00:00Z").toEpochMilli(), alarms.armedAtMillis)
    }

    @Test
    fun `it posts nothing when nothing is waiting, yet arms the next time`() = runTest {
        settings.store(SummarySchedule(enabled = true, times = listOf(SummaryTime(8, 0))))

        digest.fire()

        assertTrue(notifier.posted.isEmpty())
        assertEquals(Instant.parse("2026-12-12T08:00:00Z").toEpochMilli(), alarms.armedAtMillis)
    }

    @Test
    fun `it does nothing while the schedule is off`() = runTest {
        notifications.show(sheet(chat.id.packageName, listOf(entry("a", 1))))

        digest.fire()

        assertTrue(notifier.posted.isEmpty())
        assertNull(alarms.armedAtMillis)
        assertEquals("a stale alarm is cancelled", 1, alarms.cancels)
    }

    @Test
    fun `silent notifications and apps without a launcher entry add no count`() = runTest {
        settings.store(SummarySchedule(enabled = true, times = listOf(SummaryTime(8, 0))))
        notifications.show(
            sheet(chat.id.packageName, listOf(entry("loud", 1)), silent = listOf(entry("quiet", 2))),
            sheet("android", listOf(entry("system", 1))),
        )

        digest.fire()

        assertEquals(listOf(DigestCounts(notifications = 1, apps = 1)), notifier.posted)
    }

    @Test
    fun `what the digest emits is counts only, so a printed form cannot leak content`() = runTest {
        settings.store(SummarySchedule(enabled = true, times = listOf(SummaryTime(8, 0))))
        notifications.show(
            sheet(
                chat.id.packageName,
                listOf(entry(SENTINEL_KEY, 3, title = SENTINEL_TITLE, lockScreenTitle = SENTINEL_TITLE)),
            ),
        )

        digest.fire()

        val printed = notifier.posted.joinToString(" ") { it.toString() }
        // The sheet held a title and a body built on the sentinel key; none of it may reach what is printed.
        listOf(SENTINEL_TITLE, SENTINEL_KEY, "Body $SENTINEL_KEY", chat.label).forEach { leak ->
            assertTrue("the digest printed $leak", !printed.contains(leak))
        }
    }
}
