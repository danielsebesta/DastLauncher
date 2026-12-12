package dev.sebesta.dastlauncher.feature.glance

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar
import kotlin.time.Duration.Companion.minutes

/** When the next event happens, next to its title: relative near, a range while running, absolute later. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "en-rGB")
internal class CalendarEventTextTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val text = CalendarEventText(context, GlanceTimeText(context))

    private val now = Calendar.getInstance().apply {
        clear()
        set(2026, Calendar.DECEMBER, 12, 14, 5)
    }.timeInMillis

    @Test
    fun aStartWithinHalfAnHourRoundsUpToWholeMinutes() {
        val begin = now + 25.minutes.inWholeMilliseconds + 30_000L

        assertEquals("in 26 minutes", text.whenText(now, begin, begin + 3_600_000L))
    }

    @Test
    fun aStartExactlyHalfAnHourAwayStillReadsRelatively() {
        val begin = now + 30.minutes.inWholeMilliseconds

        assertEquals("in 30 minutes", text.whenText(now, begin, begin + 3_600_000L))
    }

    @Test
    fun aStartBeyondHalfAnHourReadsAsATime() {
        val begin = now + 31.minutes.inWholeMilliseconds

        assertEquals("14:36", text.whenText(now, begin, begin + 3_600_000L))
    }

    @Test
    fun aRunningEventReadsAsItsRange() {
        assertEquals(
            "13:05–14:35",
            text.whenText(now, now - 3_600_000L, now + 30.minutes.inWholeMilliseconds),
        )
    }

    @Test
    fun aDegenerateRunningEventReadsAsItsStart() {
        assertEquals("14:05", text.whenText(now, now, now))
    }

    @Test
    @Config(qualifiers = "cs-rCZ")
    fun theCzechWordingFollowsThePluralRules() {
        val czechContext: Context = ApplicationProvider.getApplicationContext()
        val czechText = CalendarEventText(czechContext, GlanceTimeText(czechContext))

        assertEquals(
            "za 1 minutu",
            czechText.whenText(now, now + 1.minutes.inWholeMilliseconds, now + 61.minutes.inWholeMilliseconds),
        )
        assertEquals(
            "za 3 minuty",
            czechText.whenText(now, now + 3.minutes.inWholeMilliseconds, now + 63.minutes.inWholeMilliseconds),
        )
        assertEquals(
            "za 12 minut",
            czechText.whenText(now, now + 12.minutes.inWholeMilliseconds, now + 72.minutes.inWholeMilliseconds),
        )
        assertEquals(
            "začíná právě teď",
            czechText.whenText(now, now + 20_000L, now + 3_620_000L),
        )
    }
}
