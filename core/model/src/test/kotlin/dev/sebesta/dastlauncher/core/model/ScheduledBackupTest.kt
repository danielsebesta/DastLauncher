package dev.sebesta.dastlauncher.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ScheduledBackupTest {
    private val ready = ScheduledBackupPlan(
        enabled = true,
        frequency = BackupFrequency.Weekly,
        folderChosen = true,
        passwordReady = true,
        lastSuccessEpochDay = 100,
    )

    @Test
    fun `never due without folder password or enable`() {
        assertFalse(ready.copy(enabled = false).isDue(epochDay = 200, minute = 600))
        assertFalse(ready.copy(folderChosen = false).isDue(epochDay = 200, minute = 600))
        assertFalse(ready.copy(passwordReady = false).isDue(epochDay = 200, minute = 600))
        assertNull(ready.copy(folderChosen = false).nextDueEpochDay(todayEpochDay = 200))
    }

    @Test
    fun `due on the day only after the chosen time`() {
        assertFalse(ready.isDue(epochDay = 106, minute = 600))
        assertFalse(ready.isDue(epochDay = 107, minute = 60))
        assertTrue(ready.isDue(epochDay = 107, minute = ScheduledBackupPlan.DEFAULT_MINUTE))
    }

    @Test
    fun `missed run catches up once at any time`() {
        assertTrue(ready.isDue(epochDay = 120, minute = 0))
        assertEquals(120L, ready.nextDueEpochDay(todayEpochDay = 120))
        assertEquals(107L, ready.nextDueEpochDay(todayEpochDay = 101))
    }

    @Test
    fun `first run waits for the chosen time today`() {
        val first = ready.copy(lastSuccessEpochDay = null)
        assertFalse(first.isDue(epochDay = 100, minute = 60))
        assertTrue(first.isDue(epochDay = 100, minute = 600))
        assertEquals(100L, first.nextDueEpochDay(todayEpochDay = 100))
    }

    @Test
    fun `rotation keeps newest own backups and never touches foreign files`() {
        val files = listOf(
            BackupFolderFile("own-new", modifiedEpochMillis = 500, isOwnBackup = true),
            BackupFolderFile("own-mid", modifiedEpochMillis = 300, isOwnBackup = true),
            BackupFolderFile("own-old", modifiedEpochMillis = 100, isOwnBackup = true),
            BackupFolderFile("someone-elses", modifiedEpochMillis = 1, isOwnBackup = false),
        )
        val delete = ScheduledBackupRotation.toDelete(files, retention = 2)
        assertEquals(listOf("own-old"), delete.map { it.name })
        assertTrue(ScheduledBackupRotation.toDelete(files, retention = 30).isEmpty())
        assertFalse(files.first().toString().contains("own-new"))
    }

    @Test
    fun `only failures notify`() {
        assertFalse(ScheduledBackupOutcome.Success.notifyUser)
        assertTrue(ScheduledBackupOutcome.FolderUnavailable.notifyUser)
        assertTrue(ScheduledBackupOutcome.PasswordUnavailable.notifyUser)
        assertTrue(ScheduledBackupOutcome.WriteFailed.notifyUser)
    }
}
