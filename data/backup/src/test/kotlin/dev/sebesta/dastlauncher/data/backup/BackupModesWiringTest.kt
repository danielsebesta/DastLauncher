package dev.sebesta.dastlauncher.data.backup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/**
 * The backup-UI wiring of the modes section: the exporter field, the picker/report changed
 * count, and the kept-for-missing-apps count. The section itself is [BackupModesTest]'s.
 */
class BackupModesWiringTest {
    private val work = BackupMode(
        id = "work",
        name = "Work",
        favourites = listOf(ref("com.example.mail"), ref("com.example.chat", profileKind = ProfileKind.WORK)),
        hidden = listOf(ref("com.example.game")),
        scheduleDays = listOf(1, 2, 3, 4, 5),
        scheduleStartMinute = 540,
        scheduleEndMinute = 1020,
    )

    @Test
    fun `export writes the modes section from the stored field, empty included`() {
        val text = BackupCodec.serialise(BackupCodec.export(request(StoredLauncherData(modes = listOf(work)))))
        assertTrue(text.contains("\"modes\""))
        assertFalse(text.contains("wallpaperRef"))
        assertFalse(text.contains("nfcTagId"))
        val read = parseText(text) as BackupReady
        assertEquals(listOf(work), read.document.layout.modes)

        val empty = BackupCodec.serialise(BackupCodec.export(request(StoredLauncherData())))
        val emptyRead = parseText(empty) as BackupReady
        assertEquals(emptyList<BackupMode>(), emptyRead.document.layout.modes)
    }

    @Test
    fun `export drops blank, duplicate and partial-schedule modes`() {
        val stored = StoredLauncherData(
            modes = listOf(
                work,
                work.copy(name = "Duplicate id"),
                work.copy(id = " ", name = "Blank id"),
                work.copy(id = "partial", scheduleEndMinute = null),
            ),
        )
        val exported = BackupCodec.export(request(stored)).layout.modes!!
        assertEquals(listOf("work", "partial"), exported.map { it.id })
        assertNull(exported[1].scheduleDays)
        assertNull(exported[1].scheduleStartMinute)
    }

    @Test
    fun `the plan counts modes for the picker and the report, selected by default`() {
        val document = document().copy(layout = BackupLayout(modes = listOf(work)))
        // plan() selects every BackupSection entry, as the confirmation picker does by default.
        val planned = requirePlan(
            plan(document, installed(ref("com.example.mail")), workProfile = true),
        )
        assertEquals(listOf(work), planned.applied.modes)
        assertEquals(1, planned.extras.changedCounts[BackupSection.MODES])
        // Chat (work) and game are not installed: kept in the mode, counted as kept.
        assertEquals(2, planned.counts.modeEntriesKeptForMissingApps)
    }

    @Test
    fun `clearing the modes box keeps the phone's modes and counts nothing`() {
        val document = document().copy(layout = BackupLayout(modes = listOf(work)))
        val planned = requirePlan(
            plan(
                document,
                installed(ref("com.example.mail")),
                workProfile = true,
                selected = BackupSection.entries.toSet() - BackupSection.MODES,
            ),
        )
        assertNull(planned.applied.modes)
        assertFalse(BackupSection.MODES in planned.extras.changedCounts)
        assertEquals(0, planned.counts.modeEntriesKeptForMissingApps)
    }

    @Test
    fun `a file without the section plans no modes write`() {
        val planned = requirePlan(plan(document(), installed(ref("com.example.mail"))))
        assertNull(planned.applied.modes)
        assertFalse(BackupSection.MODES in planned.extras.changedCounts)
    }

    private fun request(stored: StoredLauncherData): ExportRequest = ExportRequest(
        appVersion = "1.0.0",
        writtenOn = LocalDate.of(2026, 12, 18),
        includeUsageHistory = false,
        settings = BackupSettings(),
        webSearch = document().webSearch,
        stored = stored,
    )
}
