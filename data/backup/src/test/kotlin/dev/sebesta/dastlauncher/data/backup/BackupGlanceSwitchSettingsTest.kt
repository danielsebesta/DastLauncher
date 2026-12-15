package dev.sebesta.dastlauncher.data.backup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/**
 * The glance header's switches and battery mode (glance spec section 4) ride the settings catalog: a file
 * without them reads as the spec defaults, and written values round-trip.
 */
class BackupGlanceSwitchSettingsTest {
    @Test
    fun glanceSwitchesAndBatteryRoundTrip() {
        val settings = BackupSettings(
            flags = mapOf(
                SettingKey.GLANCE_NEXT_EVENT to true,
                SettingKey.GLANCE_NEXT_ALARM to false,
                SettingKey.GLANCE_SHOW_TIMER to false,
                SettingKey.GLANCE_WEATHER to true,
            ),
            choices = mapOf(SettingKey.GLANCE_BATTERY to SettingKey.BATTERY_OFF),
        )
        val exported = BackupCodec.export(request(settings))
        val parsed = BackupCodec.parse(BackupCodec.serialise(exported).encodeToByteArray())

        assertTrue(parsed is BackupReady)
        val resolved = (parsed as BackupReady).document.settings
        assertEquals(true, resolved.flags.getValue(SettingKey.GLANCE_NEXT_EVENT))
        assertEquals(false, resolved.flags.getValue(SettingKey.GLANCE_NEXT_ALARM))
        assertEquals(false, resolved.flags.getValue(SettingKey.GLANCE_SHOW_TIMER))
        assertEquals(true, resolved.flags.getValue(SettingKey.GLANCE_WEATHER))
        assertEquals(SettingKey.BATTERY_OFF, resolved.choices.getValue(SettingKey.GLANCE_BATTERY))
    }

    @Test
    fun aFileWithoutThemReadsTheSpecDefaults() {
        val exported = BackupCodec.export(request(BackupSettings()))

        assertEquals(false, exported.settings.flags.getValue(SettingKey.GLANCE_NEXT_EVENT))
        assertEquals(true, exported.settings.flags.getValue(SettingKey.GLANCE_NEXT_ALARM))
        assertEquals(true, exported.settings.flags.getValue(SettingKey.GLANCE_SHOW_TIMER))
        assertEquals(false, exported.settings.flags.getValue(SettingKey.GLANCE_WEATHER))
        assertEquals(SettingKey.BATTERY_SMART, exported.settings.choices.getValue(SettingKey.GLANCE_BATTERY))
    }

    @Test
    fun anUnknownBatteryChoiceReadsSmart() {
        val exported = BackupCodec.export(
            request(BackupSettings(choices = mapOf(SettingKey.GLANCE_BATTERY to "sometimes"))),
        )

        assertEquals(SettingKey.BATTERY_SMART, exported.settings.choices.getValue(SettingKey.GLANCE_BATTERY))
    }

    private fun request(settings: BackupSettings): ExportRequest = ExportRequest(
        appVersion = "1.0.0",
        writtenOn = LocalDate.of(2026, 12, 15),
        includeUsageHistory = false,
        settings = settings,
        webSearch = WebSearchChoice(defaultEngineId = WebSearchId.DUCKDUCKGO, engines = emptyList()),
        stored = StoredLauncherData(),
    )
}
