package dev.sebesta.dastlauncher.data.backup

import dev.sebesta.dastlauncher.data.backup.internal.standardWebSearch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class BackupDimTest {
    @Test
    fun aLegacyFileWithOnlyTheLegacyDimKeyMigratesOntoTheCanonicalDim() {
        val ready = parseText(
            """{"formatName":"dastlauncher-backup","formatVersion":1,"appVersion":"1","writtenOn":"2026-12-12",""" +
                """"settings":{"wallpaper_dim_percent":45}}""",
        ) as BackupReady

        assertEquals(45, ready.document.settings.numbers.getValue(SettingKey.HOME_DIM_PERCENT))
        assertFalse(ready.document.settings.numbers.containsKey(SettingKey.LEGACY_WALLPAPER_DIM_PERCENT))
        assertTrue(ready.invalidSections.isEmpty())
    }

    @Test
    fun theCanonicalDimWinsWhenBothKeysArePresent() {
        val ready = parseText(
            """{"formatName":"dastlauncher-backup","formatVersion":1,"appVersion":"1","writtenOn":"2026-12-12",""" +
                """"settings":{"wallpaper_dim_percent":70,"home_dim_percent":30}}""",
        ) as BackupReady

        assertEquals(30, ready.document.settings.numbers.getValue(SettingKey.HOME_DIM_PERCENT))
        assertFalse(ready.document.settings.numbers.containsKey(SettingKey.LEGACY_WALLPAPER_DIM_PERCENT))
        assertTrue(ready.invalidSections.isEmpty())
    }

    @Test
    fun aLegacyDimOutsideTheCanonicalRangeIsClamped() {
        val above = parseText(
            """{"formatName":"dastlauncher-backup","formatVersion":1,"appVersion":"1","writtenOn":"2026-12-12",""" +
                """"settings":{"wallpaper_dim_percent":97}}""",
        ) as BackupReady
        val below = parseText(
            """{"formatName":"dastlauncher-backup","formatVersion":1,"appVersion":"1","writtenOn":"2026-12-12",""" +
                """"settings":{"wallpaper_dim_percent":-5}}""",
        ) as BackupReady

        assertEquals(80, above.document.settings.numbers.getValue(SettingKey.HOME_DIM_PERCENT))
        assertEquals(0, below.document.settings.numbers.getValue(SettingKey.HOME_DIM_PERCENT))
    }

    @Test
    fun aMissingDimReadsAsTheExistingDefault() {
        val ready = parseText(MINIMAL_BACKUP) as BackupReady

        assertEquals(0, ready.document.settings.numbers.getValue(SettingKey.HOME_DIM_PERCENT))
    }

    @Test
    fun exportWritesTheCanonicalDimAndNeverTheLegacyKey() {
        val json = exportJson(BackupSettings(numbers = mapOf(SettingKey.HOME_DIM_PERCENT to 45)))

        assertTrue(json.contains(""""home_dim_percent": 45"""))
        assertFalse(json.contains(SettingKey.LEGACY_WALLPAPER_DIM_PERCENT))
    }

    @Test
    fun aLegacyDimInExportSettingsIsMigratedAndNeverWritten() {
        val json = exportJson(
            BackupSettings(numbers = mapOf(SettingKey.LEGACY_WALLPAPER_DIM_PERCENT to 45)),
        )
        val parsed = BackupCodec.parse(json.encodeToByteArray()) as BackupReady

        assertTrue(json.contains(""""home_dim_percent": 45"""))
        assertFalse(json.contains(SettingKey.LEGACY_WALLPAPER_DIM_PERCENT))
        assertEquals(45, parsed.document.settings.numbers.getValue(SettingKey.HOME_DIM_PERCENT))
    }

    private fun exportJson(settings: BackupSettings): String {
        val document = BackupCodec.export(
            ExportRequest(
                appVersion = "1",
                writtenOn = LocalDate.of(YEAR, MONTH, DAY),
                includeUsageHistory = false,
                settings = settings,
                webSearch = standardWebSearch(),
                stored = StoredLauncherData(),
            ),
        )
        return BackupCodec.serialise(document)
    }

    private companion object {
        const val YEAR: Int = 2026
        const val MONTH: Int = 12
        const val DAY: Int = 12
    }
}
