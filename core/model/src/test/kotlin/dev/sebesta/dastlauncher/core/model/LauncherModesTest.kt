package dev.sebesta.dastlauncher.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LauncherModesTest {
    private fun entry(pkg: String, kind: ProfileKind = ProfileKind.Personal) =
        ModeEntry(pkg, "$pkg.Main", kind)

    private val work = LauncherMode(
        id = "work",
        name = "Work",
        schedule = ModeSchedule(days = setOf(1, 2, 3, 4, 5), startMinute = 9 * 60, endMinute = 17 * 60),
        nfcTagId = "tag-work",
    )
    private val evening = LauncherMode(
        id = "evening",
        name = "Evening",
        schedule = ModeSchedule(days = setOf(1, 2, 3, 4, 5, 6, 7), startMinute = 22 * 60, endMinute = 7 * 60),
    )

    @Test
    fun `schedule covers its window and not outside it`() {
        assertTrue(work.schedule!!.covers(day = 3, minute = 10 * 60))
        assertFalse(work.schedule!!.covers(day = 3, minute = 8 * 60))
        assertFalse(work.schedule!!.covers(day = 6, minute = 10 * 60))
        assertFalse(work.schedule!!.covers(day = 3, minute = 17 * 60))
    }

    @Test
    fun `overnight window belongs to the starting day`() {
        assertTrue(evening.schedule!!.covers(day = 5, minute = 23 * 60))
        assertTrue(evening.schedule!!.covers(day = 6, minute = 6 * 60))
        assertFalse(evening.schedule!!.covers(day = 6, minute = 12 * 60))
        val fridayNight = ModeSchedule(days = setOf(5), startMinute = 22 * 60, endMinute = 7 * 60)
        assertTrue(fridayNight.covers(day = 6, minute = 6 * 60))
        assertFalse(fridayNight.covers(day = 7, minute = 6 * 60))
        assertFalse(fridayNight.covers(day = 5, minute = 6 * 60))
    }

    @Test
    fun `manual beats nfc beats schedule`() {
        val modes = listOf(work, evening)
        assertEquals(
            ModeActivation.Manual,
            LauncherModes.active(
                modes,
                manualModeId = "evening",
                tappedNfcTagId = "tag-work",
                day = 3,
                minute = 600,
            ).activation,
        )
        assertEquals(
            ModeActivation.Nfc,
            LauncherModes.active(modes, tappedNfcTagId = "tag-work", day = 3, minute = 23 * 60).activation,
        )
        assertEquals(
            "work",
            LauncherModes.active(modes, day = 3, minute = 600).mode?.id,
        )
        val none = LauncherModes.active(modes, day = 6, minute = 12 * 60)
        assertNull(none.mode)
        assertEquals(ModeActivation.None, none.activation)
    }

    @Test
    fun `do not disturb beats the schedule and waits while it is off`() {
        val quiet = LauncherMode(id = "quiet", name = "Quiet", followsDoNotDisturb = true)
        val modes = listOf(work, quiet)

        val on = LauncherModes.active(modes, day = 3, minute = 600, doNotDisturbOn = true)
        assertEquals("quiet", on.mode?.id)
        assertEquals(ModeActivation.DoNotDisturb, on.activation)

        assertEquals("work", LauncherModes.active(modes, day = 3, minute = 600).mode?.id)
        assertEquals(
            ModeActivation.Manual,
            LauncherModes.active(modes, manualModeId = "work", day = 3, minute = 600, doNotDisturbOn = true).activation,
        )
        assertEquals(
            ModeActivation.Nfc,
            LauncherModes.active(modes, tappedNfcTagId = "tag-work", day = 3, minute = 600, doNotDisturbOn = true)
                .activation,
        )
    }

    @Test
    fun `unknown manual or nfc id falls through instead of guessing`() {
        val active = LauncherModes.active(
            listOf(work),
            manualModeId = "deleted",
            tappedNfcTagId = "unknown",
            day = 3,
            minute = 600,
        )
        assertEquals("work", active.mode?.id)
        assertEquals(ModeActivation.Schedule, active.activation)
    }

    @Test
    fun `sanitised drops private entries and duplicates`() {
        val mode = LauncherMode(
            id = "x",
            name = "  Mixed  ",
            favourites = listOf(
                entry("com.a"),
                entry("com.secret", ProfileKind.Private),
                entry("com.a"),
                entry("com.work", ProfileKind.Work),
            ),
            hidden = listOf(entry("com.secret", ProfileKind.Private)),
        ).sanitised()
        assertEquals("Mixed", mode.name)
        assertEquals(listOf("com.a", "com.work"), mode.favourites.map { it.packageName })
        assertTrue(mode.hidden.isEmpty())
        assertFalse(mode.toString().contains("com.a"))
    }

    @Test
    fun `backup eligible modes are sanitised and capped`() {
        val modes = (1..20).map {
            LauncherMode(id = "m$it", name = "M$it", favourites = listOf(entry("com.secret", ProfileKind.Private)))
        }
        val eligible = LauncherModes.backupEligible(modes)
        assertEquals(LauncherMode.MAX_MODES, eligible.size)
        assertTrue(eligible.all { it.favourites.isEmpty() })
    }
}
