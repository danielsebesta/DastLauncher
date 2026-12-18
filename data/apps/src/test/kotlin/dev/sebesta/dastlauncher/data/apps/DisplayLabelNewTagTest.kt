package dev.sebesta.dastlauncher.data.apps

import dev.sebesta.dastlauncher.core.model.AppEntryId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The label every surface shows, and the "New" tag's time window. */
class DisplayLabelNewTagTest {
    @Test
    fun `line breaks of every kind become spaces`() {
        assertEquals("Alpha Bravo", displayLabel("Alpha\nBravo", "example.alpha"))
        assertEquals("Alpha Bravo", displayLabel("Alpha\r\nBravo", "example.alpha"))
        assertEquals("Alpha Bravo", displayLabel("Alpha\u2028Bravo", "example.alpha"))
        assertEquals("Alpha Bravo", displayLabel("Alpha\u2029Bravo", "example.alpha"))
        assertEquals("Alpha Bravo", displayLabel("Alpha\u0085Bravo", "example.alpha"))
    }

    @Test
    fun `invisible formatting characters are dropped`() {
        // Zero-width space, bidi marks and a byte-order mark must not split identical names.
        assertEquals("Alpha", displayLabel("Al\u200Bpha", "example.alpha"))
        assertEquals("Alpha", displayLabel("\u200EAlpha\u200F", "example.alpha"))
        assertEquals("Alpha", displayLabel("\uFEFFAlpha", "example.alpha"))
    }

    @Test
    fun `the label is trimmed and a blank label falls back to the package name`() {
        assertEquals("Alpha", displayLabel("  Alpha  ", "example.alpha"))
        assertEquals("example.alpha", displayLabel("", "example.alpha"))
        assertEquals("example.alpha", displayLabel(" \n ", "example.alpha"))
        assertEquals("example.alpha", displayLabel("\u200B\u200E", "example.alpha"))
    }

    @Test
    fun `ordinary labels pass through unchanged including diacritics`() {
        assertEquals("Česká pošta", displayLabel("Česká pošta", "example.post"))
        assertEquals("1Password", displayLabel("1Password", "example.one"))
    }

    private val firstRun = 1_000_000L
    private val marks = LaunchMarks(firstRunAt = firstRun)
    private val day = 24L * 60 * 60 * 1000

    @Test
    fun `an app installed after first run inside three days and never launched is new`() {
        val installed = firstRun + day

        assertTrue(isNew(installed, marks, launchedInstallTime = null, now = installed + day))
    }

    @Test
    fun `an app installed at or before first run is never new`() {
        assertFalse(isNew(firstRun, marks, null, now = firstRun + day))
        assertFalse(isNew(firstRun - 1, marks, null, now = firstRun + day))
        assertFalse(isNew(0, LaunchMarks(firstRunAt = -1), null, now = day))
        assertFalse(isNew(-5, LaunchMarks(firstRunAt = -10), null, now = day))
    }

    @Test
    fun `the tag runs out exactly three days after install`() {
        val installed = firstRun + day

        assertTrue(isNew(installed, marks, null, now = installed + NEW_TAG_DURATION_MS - 1))
        assertFalse(isNew(installed, marks, null, now = installed + NEW_TAG_DURATION_MS))
    }

    @Test
    fun `launching the installed copy clears the tag but a reinstall brings it back`() {
        val installed = firstRun + day

        assertFalse(isNew(installed, marks, launchedInstallTime = installed, now = installed + day))
        assertTrue(isNew(installed + day, marks, launchedInstallTime = installed, now = installed + day))
    }

    @Test
    fun `a small clock skew is tolerated and a far future install time is not new`() {
        val now = firstRun + day

        assertTrue(isNew(now + 60_000, marks, null, now = now))
        assertFalse(isNew(now + 60_001, marks, null, now = now))
    }

    @Test
    fun `launch marks print counts only`() {
        val id = AppEntryId("example.secret", "example.Main", 0)
        val printed = LaunchMarks(firstRunAt = 7, launchedInstallTimes = mapOf(id to 9)).toString()

        assertEquals("LaunchMarks(firstRunAt=7, launchedCount=1)", printed)
        assertFalse(printed.contains("example.secret"))
    }
}
