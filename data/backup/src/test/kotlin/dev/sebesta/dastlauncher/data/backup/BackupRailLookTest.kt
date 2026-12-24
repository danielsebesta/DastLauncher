package dev.sebesta.dastlauncher.data.backup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupRailLookTest {
    @Test
    fun aBackupFromTheNamedSizesReadsAsLetterSizesAtFullSpacing() {
        mapOf("compact" to 15, "default" to 18, "large" to 23, "huge" to 18).forEach { (name, letterSp) ->
            val ready = parse(""""rail_size":"$name"""")

            assertEquals(letterSp, ready.document.settings.numbers.getValue(SettingKey.RAIL_LETTER_SP))
            assertEquals(100, ready.document.settings.numbers.getValue(SettingKey.RAIL_SPACING_PERCENT))
            assertFalse(ready.document.settings.choices.containsKey(SettingKey.LEGACY_RAIL_SIZE))
            assertTrue(ready.invalidSections.isEmpty())
        }
    }

    @Test
    fun theLetterSizeWinsOverTheNamedOne() {
        val ready = parse(""""rail_size":"large","rail_letter_sp":12,"rail_spacing_percent":45""")

        assertEquals(12, ready.document.settings.numbers.getValue(SettingKey.RAIL_LETTER_SP))
        assertEquals(45, ready.document.settings.numbers.getValue(SettingKey.RAIL_SPACING_PERCENT))
    }

    private fun parse(settings: String) = parseText(
        """{"formatName":"dastlauncher-backup","formatVersion":1,"appVersion":"1","writtenOn":"2026-12-12",""" +
            """"settings":{$settings}}""",
    ) as BackupReady
}
