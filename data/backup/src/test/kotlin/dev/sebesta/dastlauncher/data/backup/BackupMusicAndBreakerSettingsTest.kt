package dev.sebesta.dastlauncher.data.backup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/** The marked music apps (parity M3) and the usage-breaker pause seconds (parity T5) ride the settings catalog. */
class BackupMusicAndBreakerSettingsTest {
    @Test
    fun musicAppPackagesAndPauseSecondsRoundTrip() {
        val settings = BackupSettings(
            lists = mapOf(SettingKey.MUSIC_APP_PACKAGES to listOf("com.example.music", "com.example.player")),
            numbers = mapOf(SettingKey.USAGE_BREAKER_PAUSE_SECONDS to 12),
        )
        val exported = BackupCodec.export(request(settings))
        val parsed = BackupCodec.parse(BackupCodec.serialise(exported).encodeToByteArray())

        assertTrue(parsed is BackupReady)
        val document = (parsed as BackupReady).document
        assertEquals(exported, document)
        assertEquals(
            listOf("com.example.music", "com.example.player"),
            document.settings.lists.getValue(SettingKey.MUSIC_APP_PACKAGES),
        )
        assertEquals(12, document.settings.numbers.getValue(SettingKey.USAGE_BREAKER_PAUSE_SECONDS))
    }

    @Test
    fun defaultsAreFiveSecondsAndAnEmptyList() {
        val exported = BackupCodec.export(request(BackupSettings()))

        assertEquals(5, exported.settings.numbers.getValue(SettingKey.USAGE_BREAKER_PAUSE_SECONDS))
        assertTrue(exported.settings.lists.getValue(SettingKey.MUSIC_APP_PACKAGES).isEmpty())
    }

    @Test
    fun outOfRangePauseSecondsResolveToTheDefault() {
        val exported = BackupCodec.export(
            request(BackupSettings(numbers = mapOf(SettingKey.USAGE_BREAKER_PAUSE_SECONDS to 999))),
        )

        assertEquals(5, exported.settings.numbers.getValue(SettingKey.USAGE_BREAKER_PAUSE_SECONDS))
    }

    private fun request(settings: BackupSettings): ExportRequest = ExportRequest(
        appVersion = "1.0.0",
        writtenOn = LocalDate.of(2026, 12, 12),
        includeUsageHistory = false,
        settings = settings,
        webSearch = WebSearchChoice(defaultEngineId = WebSearchId.DUCKDUCKGO, engines = emptyList()),
        stored = StoredLauncherData(),
    )
}
