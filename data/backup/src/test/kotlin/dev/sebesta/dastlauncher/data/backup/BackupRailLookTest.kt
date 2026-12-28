package dev.sebesta.dastlauncher.data.backup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupRailLookTest {
    @Test
    fun aBackupFromTheNamedSizesKeepsChosenSizesAndGivesTheRestTheDefault() {
        mapOf(
            "compact" to (15 to 100),
            "default" to (14 to 15),
            "large" to (23 to 100),
            "huge" to (14 to 15),
        ).forEach { (name, look) ->
            val (letterSp, spacingPercent) = look
            val ready = parse(""""rail_size":"$name"""")

            assertEquals(letterSp, ready.document.settings.numbers.getValue(SettingKey.RAIL_LETTER_SP))
            assertEquals(spacingPercent, ready.document.settings.numbers.getValue(SettingKey.RAIL_SPACING_PERCENT))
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
