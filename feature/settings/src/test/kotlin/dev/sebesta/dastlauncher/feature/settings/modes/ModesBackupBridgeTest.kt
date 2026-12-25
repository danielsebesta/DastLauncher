package dev.sebesta.dastlauncher.feature.settings.modes

import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.ModeEntry
import dev.sebesta.dastlauncher.core.model.ModeSchedule
import dev.sebesta.dastlauncher.core.model.ProfileKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ModesBackupBridgeTest {
    private val work = LauncherMode(
        id = "work",
        name = "Work",
        favourites = listOf(
            ModeEntry("com.example.mail", ".Main", ProfileKind.Personal),
            ModeEntry("com.example.secret", ".Main", ProfileKind.Private),
            ModeEntry("com.example.chat", ".Main", ProfileKind.Clone),
        ),
        hidden = listOf(ModeEntry("com.example.game", ".Main", ProfileKind.Personal)),
        wallpaperRef = "content://media/external/images/1",
        schedule = ModeSchedule(days = setOf(1, 2, 3, 4, 5), startMinute = 540, endMinute = 1020),
        nfcTagId = "04a1b2c3",
        followsDoNotDisturb = true,
    )

    @Test
    fun `export strips private entries`() {
        val exported = ModesBackupBridge.exportModes(listOf(work)).single()
        assertEquals(listOf("com.example.mail", "com.example.chat"), exported.favourites.map { it.packageName })
        assertEquals("WORK", exported.favourites[1].profileKind.name)
        assertEquals(listOf(1, 2, 3, 4, 5), exported.scheduleDays)
    }

    @Test
    fun `import restores the tag but not the wallpaper and counts missing apps kept`() {
        val exported = ModesBackupBridge.exportModes(listOf(work))
        val installed = setOf(
            ModesBackupBridge.installedKey(ModeEntry("com.example.mail", ".Main", ProfileKind.Personal)),
        )
        val (restored, report) = ModesBackupBridge.importModes(exported, installed)
        val mode = restored.single()
        assertNull(mode.wallpaperRef)
        assertEquals(work.nfcTagId, mode.nfcTagId)
        assertEquals(work.schedule, mode.schedule)
        assertTrue(mode.followsDoNotDisturb)
        assertEquals(1, report.modesImported)
        assertEquals(2, report.entriesKeptForMissingApps)
        assertTrue(mode.favourites.any { it.packageName == "com.example.chat" })
    }
}
