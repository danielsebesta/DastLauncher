package dev.sebesta.dastlauncher.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LauncherModeStorageTest {
    private fun entry(pkg: String, kind: ProfileKind = ProfileKind.Personal) =
        ModeEntry(pkg, "$pkg.Main", kind)

    private val work = LauncherMode(
        id = "work",
        name = "Work",
        favourites = listOf(entry("com.mail"), entry("com.chat", ProfileKind.Work)),
        hidden = listOf(entry("com.game")),
        wallpaperRef = "content://wallpapers/work",
        schedule = ModeSchedule(days = setOf(5, 1, 3), startMinute = 9 * 60, endMinute = 17 * 60),
        nfcTagId = "tag-work",
    )
    private val evening = LauncherMode(id = "evening", name = "Evening")

    @Test
    fun `round trip keeps order schedule and manual override`() {
        val stored = LauncherModeStorage.flatten(listOf(work, evening), manualModeId = "evening")
        val restored = LauncherModeStorage.unflatten(stored)
        assertEquals(listOf("work", "evening"), restored.modes.map { it.id })
        assertEquals("evening", restored.manualModeId)
        val restoredWork = restored.modes.first()
        assertEquals(listOf("com.mail", "com.chat"), restoredWork.favourites.map { it.packageName })
        assertEquals(ProfileKind.Work, restoredWork.favourites[1].profileKind)
        assertEquals(listOf("com.game"), restoredWork.hidden.map { it.packageName })
        assertEquals(setOf(1, 3, 5), restoredWork.schedule?.days)
        assertEquals("tag-work", restoredWork.nfcTagId)
        assertEquals("content://wallpapers/work", restoredWork.wallpaperRef)
    }

    @Test
    fun `private entries never become records and never come back`() {
        val mixed = work.copy(
            favourites = listOf(entry("com.secret", ProfileKind.Private), entry("com.mail")),
            hidden = listOf(entry("com.secret", ProfileKind.Private)),
        )
        val stored = LauncherModeStorage.flatten(listOf(mixed))
        assertFalse(stored.entries.any { it.packageName == "com.secret" })
        assertFalse(stored.toString().contains("com.mail"))

        val foreign = stored.copy(
            entries = stored.entries + ModeEntryRecord(
                modeId = "work",
                list = ModeEntryList.Favourites,
                position = 9,
                packageName = "com.secret",
                activityName = "com.secret.Main",
                profile = "private",
            ),
        )
        val restored = LauncherModeStorage.unflatten(foreign)
        assertEquals(listOf("com.mail"), restored.modes.single().favourites.map { it.packageName })
    }

    @Test
    fun `only the first mode keeps following do not disturb`() {
        val both = listOf(evening.copy(followsDoNotDisturb = true), work.copy(followsDoNotDisturb = true))

        val stored = LauncherModeStorage.flatten(both)
        assertEquals(listOf(true, false), stored.modes.map { it.followsDoNotDisturb })

        val foreign = stored.copy(modes = stored.modes.map { it.copy(followsDoNotDisturb = true) })
        assertEquals(listOf(true, false), LauncherModeStorage.unflatten(foreign).modes.map { it.followsDoNotDisturb })
    }

    @Test
    fun `clone is stored as work`() {
        val stored = LauncherModeStorage.flatten(
            listOf(work.copy(favourites = listOf(entry("com.clone", ProfileKind.Clone)), hidden = emptyList())),
        )
        assertEquals(LauncherModeStorage.PROFILE_WORK, stored.entries.single().profile)
        assertEquals(
            ProfileKind.Work,
            LauncherModeStorage.unflatten(stored).modes.single().favourites.single().profileKind,
        )
    }

    @Test
    fun `backup records strip the wallpaper`() {
        val stored = LauncherModeStorage.flatten(listOf(work), forBackup = true)
        assertNull(stored.modes.single().wallpaperRef)
        assertEquals("tag-work", stored.modes.single().nfcTagId)
        assertEquals(3, stored.entries.size)
    }

    @Test
    fun `duplicate ids and tags keep the first, caps apply`() {
        val modes = listOf(work, work.copy(name = "Copy"), evening.copy(nfcTagId = "tag-work")) +
            (1..20).map { LauncherMode(id = "m$it", name = "M$it") }
        val restored = LauncherModeStorage.unflatten(LauncherModeStorage.flatten(modes))
        assertEquals(LauncherMode.MAX_MODES, restored.modes.size)
        assertEquals("Work", restored.modes.first().name)
        assertNull(restored.modes.first { it.id == "evening" }.nfcTagId)
    }

    @Test
    fun `damaged records read as fewer modes, never a crash`() {
        val stored = StoredModes(
            modes = listOf(
                ModeRecord(id = "", name = "Blank id", position = 0),
                ModeRecord(id = "noname", name = "  ", position = 1),
                ModeRecord(
                    id = "badschedule",
                    name = "Bad schedule",
                    position = 2,
                    scheduleDays = "1,9",
                    scheduleStartMinute = 0,
                    scheduleEndMinute = 60,
                ),
                ModeRecord(
                    id = "half",
                    name = "Half schedule",
                    position = 3,
                    scheduleDays = "1",
                    scheduleStartMinute = null,
                    scheduleEndMinute = 60,
                ),
            ),
            entries = listOf(
                ModeEntryRecord("badschedule", ModeEntryList.Favourites, 1, "com.b", "com.b.Main", "personal"),
                ModeEntryRecord("badschedule", ModeEntryList.Favourites, 0, "com.a", "com.a.Main", "personal"),
                ModeEntryRecord("badschedule", ModeEntryList.Favourites, 2, "com.a", "com.a.Main", "personal"),
                ModeEntryRecord("ghost", ModeEntryList.Favourites, 0, "com.g", "com.g.Main", "personal"),
            ),
            manualModeId = "deleted",
        )
        val restored = LauncherModeStorage.unflatten(stored)
        assertEquals(listOf("badschedule", "half"), restored.modes.map { it.id })
        assertTrue(restored.modes.all { it.schedule == null })
        assertEquals(listOf("com.a", "com.b"), restored.modes.first().favourites.map { it.packageName })
        assertNull(restored.manualModeId)
    }

    @Test
    fun `manual override naming no mode is dropped on write`() {
        assertNull(LauncherModeStorage.flatten(listOf(work), manualModeId = "gone").manualModeId)
        assertEquals("work", LauncherModeStorage.flatten(listOf(work), manualModeId = "work").manualModeId)
    }
}
