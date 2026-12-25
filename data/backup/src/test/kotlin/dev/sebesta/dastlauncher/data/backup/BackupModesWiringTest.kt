package dev.sebesta.dastlauncher.data.backup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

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
    private val tagged = work.copy(nfcTagId = "04a1b2c3d4e5f6")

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
    fun `a tag number is written only when it is asked for`() {
        val stored = StoredLauncherData(modes = listOf(tagged))

        val plain = BackupCodec.serialise(BackupCodec.export(request(stored)))
        assertFalse(plain.contains("04a1b2c3d4e5f6"))
        assertEquals(listOf(work), (parseText(plain) as BackupReady).document.layout.modes)

        val protected = BackupCodec.serialise(BackupCodec.export(request(stored).copy(includeNfcTags = true)))
        assertEquals(listOf(tagged), (parseText(protected) as BackupReady).document.layout.modes)
    }

    @Test
    fun `a damaged tag number leaves the mode without a tag`() {
        val stored = StoredLauncherData(modes = listOf(tagged))
        val text = BackupCodec.serialise(BackupCodec.export(request(stored).copy(includeNfcTags = true)))

        val read = parseText(text.replace("04a1b2c3d4e5f6", "not a tag")) as BackupReady

        assertEquals(listOf(work), read.document.layout.modes)
        assertFalse(BackupSection.MODES in read.invalidSections)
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
        val planned = requirePlan(
            plan(document, installed(ref("com.example.mail")), workProfile = true),
        )
        assertEquals(listOf(work), planned.applied.modes)
        assertEquals(1, planned.extras.changedCounts[BackupSection.MODES])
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
