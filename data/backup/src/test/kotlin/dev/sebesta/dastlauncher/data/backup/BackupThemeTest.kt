package dev.sebesta.dastlauncher.data.backup

import dev.sebesta.dastlauncher.data.backup.internal.resolved
import dev.sebesta.dastlauncher.data.backup.internal.standardWebSearch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class BackupThemeTest {
    @Test
    fun everyThemeAndBlackBackgroundSurvivesExportAndParse() {
        for (choice in listOf(SettingKey.THEME_SYSTEM, SettingKey.THEME_LIGHT, SettingKey.THEME_DARK)) {
            for (black in listOf(false, true)) {
                val json = export(BackupTheme.with(BackupSettings(), choice, black))
                val settings = (BackupCodec.parse(json.encodeToByteArray()) as BackupReady).document.settings

                assertEquals(choice, BackupTheme.choice(settings))
                assertEquals(black, BackupTheme.blackBackground(settings))
                assertFalse(json.contains(SettingKey.THEME_PURE_BLACK))
            }
        }
    }

    @Test
    fun aFileWithThePureBlackChoiceRestoresAsDarkWithABlackBackground() {
        val settings = parsed(""""theme":"pure_black"""")

        assertEquals(SettingKey.THEME_DARK, BackupTheme.choice(settings))
        assertTrue(BackupTheme.blackBackground(settings))
    }

    @Test
    fun aFileWithDarkAndTheFlagRestoresBoth() {
        val settings = parsed(""""theme":"dark","black_background":true""")

        assertEquals(SettingKey.THEME_DARK, BackupTheme.choice(settings))
        assertTrue(BackupTheme.blackBackground(settings))
    }

    @Test
    fun aFileWithOnlyTheFlagKeepsFollowingTheSystem() {
        val settings = parsed(""""black_background":true""")

        assertEquals(SettingKey.THEME_SYSTEM, BackupTheme.choice(settings))
        assertTrue(BackupTheme.blackBackground(settings))
    }

    @Test
    fun anUnknownThemeFollowsTheSystem() {
        val settings = BackupSettings(choices = mapOf(SettingKey.THEME to "neon")).resolved()

        assertEquals(SettingKey.THEME_SYSTEM, BackupTheme.choice(settings))
        assertFalse(BackupTheme.blackBackground(settings))
    }

    private fun parsed(settings: String): BackupSettings {
        val ready = parseText(
            """{"formatName":"dastlauncher-backup","formatVersion":1,"appVersion":"1","writtenOn":"2026-12-12",""" +
                """"settings":{$settings}}""",
        ) as BackupReady
        assertTrue(ready.invalidSections.isEmpty())
        return ready.document.settings
    }

    private fun export(settings: BackupSettings): String = BackupCodec.serialise(
        BackupCodec.export(
            ExportRequest(
                appVersion = "1",
                writtenOn = LocalDate.of(YEAR, MONTH, DAY),
                includeUsageHistory = false,
                settings = settings,
                webSearch = standardWebSearch(),
                stored = StoredLauncherData(),
            ),
        ),
    )

    private companion object {
        const val YEAR: Int = 2026
        const val MONTH: Int = 12
        const val DAY: Int = 12
    }
}
