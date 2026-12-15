package dev.sebesta.dastlauncher.data.apps

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.concurrent.TimeUnit

class NewTagTest {
    private val day = TimeUnit.DAYS.toMillis(1)
    private val firstRun = 100 * day
    private val marks = LaunchMarks(firstRunAt = firstRun)

    private class Case(
        val name: String,
        val installedAt: Long,
        val now: Long,
        val launchedInstallTime: Long? = null,
        val expected: Boolean,
    )

    @Test
    fun `the tag follows the three rules of the spec`() {
        val cases = listOf(
            Case("installed a day after the first run", firstRun + day, firstRun + 2 * day, expected = true),
            Case("installed just now", firstRun + day, firstRun + day, expected = true),
            Case("one minute short of three days", firstRun + day, firstRun + 4 * day - 60_000, expected = true),
            Case("three days old", firstRun + day, firstRun + 4 * day, expected = false),
            Case("restored during device setup, before the first run", firstRun - day, firstRun, expected = false),
            Case("installed at the first run", firstRun, firstRun + day, expected = false),
            Case("launched since", firstRun + day, firstRun + 2 * day, firstRun + day, expected = false),
            // Reinstalling changes the install time, so the earlier launch no longer counts.
            Case("launched, then reinstalled", firstRun + 2 * day, firstRun + 2 * day, firstRun + day, expected = true),
            // A clock set back or a broken install-time report must not pin the tag on forever.
            Case("install time in the future", firstRun + 3 * day, firstRun + 2 * day, expected = false),
            Case("install time at the epoch", 0, firstRun + day, expected = false),
        )

        cases.forEach {
            assertEquals(it.name, it.expected, isNew(it.installedAt, marks, it.launchedInstallTime, it.now))
        }
    }
}
