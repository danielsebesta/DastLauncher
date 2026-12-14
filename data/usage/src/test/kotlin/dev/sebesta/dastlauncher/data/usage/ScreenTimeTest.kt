package dev.sebesta.dastlauncher.data.usage

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.Instant
import java.time.ZoneId

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ScreenTimeTest {
    private val reader = FakeReader()

    private fun screenTime(resolve: (Intent) -> Boolean = { true }) = AndroidScreenTime(reader, resolve)

    @Test
    fun `without usage access there are no minutes`() {
        reader.access = false

        assertNull(screenTime().todayMinutes("com.example"))
        assertEquals(false, screenTime().hasUsageAccess())
    }

    @Test
    fun `minutes are the foreground millis of today floored to whole minutes`() {
        reader.access = true
        reader.millis = 42 * 60_000L + 30_000L

        assertEquals(42, screenTime().todayMinutes("com.example"))
    }

    @Test
    fun `a failed read gives no minutes`() {
        reader.access = true
        reader.millis = null

        assertNull(screenTime().todayMinutes("com.example"))
    }

    @Test
    fun `the screen-time screen prefers the package extra`() {
        val intent = screenTime().screenTimeScreen("com.example")

        assertEquals(Settings.ACTION_APP_USAGE_SETTINGS, intent?.action)
        assertEquals("com.example", intent?.extras?.getString(Settings.EXTRA_APP_PACKAGE))
    }

    @Test
    fun `when the extra form does not resolve the data uri form is tried`() {
        val intent = screenTime { candidate -> candidate.extras?.getString(Settings.EXTRA_APP_PACKAGE) == null }
            .screenTimeScreen("com.example")

        assertEquals(Settings.ACTION_APP_USAGE_SETTINGS, intent?.action)
        assertEquals(Uri.parse("package:com.example"), intent?.data)
    }

    @Test
    fun `no screen at all when nothing resolves, so the row is hidden`() {
        assertNull(screenTime(resolve = { false }).screenTimeScreen("com.example"))
    }

    @Test
    fun `usage access settings opens the system page`() {
        assertEquals(Settings.ACTION_USAGE_ACCESS_SETTINGS, screenTime().usageAccessSettings().action)
    }

    @Test
    fun `day start is local midnight in the given zone`() {
        val utc = ZoneId.of("UTC")
        assertEquals(
            Instant.parse("2026-12-14T00:00:00Z").toEpochMilli(),
            dayStartMillis(Instant.parse("2026-12-14T13:45:00Z").toEpochMilli(), utc),
        )

        val prague = ZoneId.of("Europe/Prague")
        assertEquals(
            Instant.parse("2026-12-13T23:00:00Z").toEpochMilli(),
            dayStartMillis(Instant.parse("2026-12-14T13:45:00Z").toEpochMilli(), prague),
        )
    }

    private class FakeReader : UsageStatsReader {
        var access = true
        var millis: Long? = 0L

        override fun hasAccess(): Boolean = access

        // Mirrors the real reader: no access means no read at all.
        override fun foregroundMillisToday(packageName: String): Long? = if (access) millis else null
    }
}
