package dev.sebesta.dastlauncher.data.backup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The modes section: round trip, absent-versus-empty, private entries
 * dropped, and no wallpaper or NFC field anywhere in the written file.
 * Format stays version 1 because the decoder ignores unknown sections.
 */
class BackupModesTest {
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
    fun `a mode with schedule round trips and writes no wallpaper or tag field`() {
        val document = document().copy(layout = BackupLayout(modes = listOf(work)))
        val text = BackupCodec.serialise(document)
        assertFalse(text.contains("\"wallpaperRef\""))
        assertFalse(text.contains("\"nfcTagId\""))
        val read = parseText(text) as BackupReady
        assertEquals(listOf(work), read.document.layout.modes)
        assertFalse(BackupSection.MODES in read.invalidSections)
        assertFalse(BackupSection.MODES in read.missingSections)
    }

    @Test
    fun `a file without the section keeps modes and does not warn`() {
        val read = parseText(MINIMAL_BACKUP) as BackupReady
        assertNull(read.document.layout.modes)
        assertFalse(BackupSection.MODES in read.missingSections)
        assertFalse(BackupCodec.serialise(document()).contains("\"modes\""))
    }

    @Test
    fun `an empty section round trips as empty, not as missing`() {
        val document = document().copy(layout = BackupLayout(modes = emptyList()))
        val read = parseText(BackupCodec.serialise(document)) as BackupReady
        assertEquals(emptyList<BackupMode>(), read.document.layout.modes)
    }

    @Test
    fun `a private entry is dropped and a partial schedule drops only the schedule`() {
        val read = parseText(
            """{"formatName":"dastlauncher-backup","formatVersion":1,"appVersion":"1",""" +
                """"writtenOn":"2026-12-12","modes":[{"id":"work","name":"Work",""" +
                """"favourites":[{"packageName":"com.example.secret","activityName":".Main",""" +
                """"profileKind":"private"},{"packageName":"com.example.mail","activityName":".Main",""" +
                """"profileKind":"personal"}],"hidden":[],"scheduleDays":[1,2]}]}""",
        ) as BackupReady
        val mode = read.document.layout.modes!!.single()
        assertEquals(listOf(ref("com.example.mail")), mode.favourites)
        assertNull(mode.scheduleDays)
    }

    @Test
    fun `an unreadable or over-cap section is invalid and keeps current modes`() {
        val bad = parseText(
            """{"formatName":"dastlauncher-backup","formatVersion":1,"appVersion":"1",""" +
                """"writtenOn":"2026-12-12","modes":[{"name":"No id"}]}""",
        ) as BackupReady
        assertNull(bad.document.layout.modes)
        assertTrue(BackupSection.MODES in bad.invalidSections)

        val many = (1..17).joinToString(",") { """{"id":"m$it","name":"M$it"}""" }
        val overCap = parseText(
            """{"formatName":"dastlauncher-backup","formatVersion":1,"appVersion":"1",""" +
                """"writtenOn":"2026-12-12","modes":[$many]}""",
        ) as BackupReady
        assertNull(overCap.document.layout.modes)
        assertTrue(BackupSection.MODES in overCap.invalidSections)
    }
}
