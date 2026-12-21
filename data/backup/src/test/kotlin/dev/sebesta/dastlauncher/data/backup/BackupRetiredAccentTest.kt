package dev.sebesta.dastlauncher.data.backup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupRetiredAccentTest {
    @Test
    fun aBackupWithAManualAccentRestoresAndDropsTheAccent() {
        val ready = parseText(
            """{"formatName":"dastlauncher-backup","formatVersion":1,"appVersion":"0.1.0","writtenOn":"2026-12-12",""" +
                """"settings":{"theme":"dark","accent_source":"custom","custom_accent":"1E88E5",""" +
                """"preset_accent":"Teal"}}""",
        ) as BackupReady

        val settings = ready.document.settings
        assertTrue(ready.invalidSections.isEmpty())
        assertEquals(SettingKey.THEME_DARK, settings.choices[SettingKey.THEME])
        assertFalse(settings.choices.containsKey("accent_source"))
        assertFalse(settings.texts.containsKey("custom_accent"))
        assertFalse(settings.texts.containsKey("preset_accent"))
    }
}
