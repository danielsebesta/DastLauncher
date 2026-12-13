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
    fun everyThemeRoundTripsThroughTheLegacyPair() {
        for (choice in CHOICES) {
            val written = BackupTheme.withChoice(BackupSettings(), choice)

            assertEquals(choice, BackupTheme.effectiveChoice(written))
            assertEquals(choice, BackupTheme.effectiveChoice(written.resolvedForTest()))
        }
    }

    @Test
    fun pureBlackIsWrittenAsDarkWithTheBlackBackgroundFlag() {
        val written = BackupTheme.withChoice(BackupSettings(), SettingKey.THEME_PURE_BLACK)

        assertEquals(SettingKey.THEME_DARK, written.choices.getValue(SettingKey.THEME))
        assertEquals(true, written.flags.getValue(SettingKey.BLACK_BACKGROUND))
    }

    @Test
    fun aLegacyDarkWithTheBlackBackgroundFlagRestoresAsPureBlack() {
        val legacy = BackupSettings(
            choices = mapOf(SettingKey.THEME to SettingKey.THEME_DARK),
            flags = mapOf(SettingKey.BLACK_BACKGROUND to true),
        )

        assertEquals(SettingKey.THEME_PURE_BLACK, BackupTheme.effectiveChoice(legacy))
        assertEquals(SettingKey.THEME_PURE_BLACK, BackupTheme.effectiveChoice(legacy.resolvedForTest()))
    }

    @Test
    fun aLegacyFlagAloneRestoresAsPureBlack() {
        val legacy = BackupSettings(flags = mapOf(SettingKey.BLACK_BACKGROUND to true))

        assertEquals(SettingKey.THEME_PURE_BLACK, BackupTheme.effectiveChoice(legacy))
        assertEquals(SettingKey.THEME_PURE_BLACK, BackupTheme.effectiveChoice(legacy.resolvedForTest()))
    }

    @Test
    fun aPureBlackChoiceInAFileRestoresAsPureBlackWithTheLegacyWirePair() {
        val written = BackupSettings(choices = mapOf(SettingKey.THEME to SettingKey.THEME_PURE_BLACK))
        val resolved = written.resolvedForTest()

        assertEquals(SettingKey.THEME_PURE_BLACK, BackupTheme.effectiveChoice(resolved))
        assertEquals(SettingKey.THEME_DARK, resolved.choices.getValue(SettingKey.THEME))
        assertEquals(true, resolved.flags.getValue(SettingKey.BLACK_BACKGROUND))
    }

    @Test
    fun lightKeepsWinningOverTheBlackBackgroundFlag() {
        val legacy = BackupSettings(
            choices = mapOf(SettingKey.THEME to SettingKey.THEME_LIGHT),
            flags = mapOf(SettingKey.BLACK_BACKGROUND to true),
        )

        assertEquals(SettingKey.THEME_LIGHT, BackupTheme.effectiveChoice(legacy.resolvedForTest()))
    }

    @Test
    fun pureBlackSurvivesExportSerialiseAndParse() {
        val settings = BackupTheme.withChoice(BackupSettings(), SettingKey.THEME_PURE_BLACK)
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
        val json = BackupCodec.serialise(document)
        val parsed = BackupCodec.parse(json.encodeToByteArray()) as BackupReady

        assertEquals(SettingKey.THEME_PURE_BLACK, BackupTheme.effectiveChoice(parsed.document.settings))
        assertEquals(SettingKey.THEME_DARK, parsed.document.settings.choices.getValue(SettingKey.THEME))
        assertEquals(true, parsed.document.settings.flags.getValue(SettingKey.BLACK_BACKGROUND))
        assertFalse(json.contains(SettingKey.THEME_PURE_BLACK))
    }

    @Test
    fun aLegacyFileWithDarkAndTheFlagParsesAsPureBlack() {
        val ready = parseText(
            """{"formatName":"dastlauncher-backup","formatVersion":1,"appVersion":"1","writtenOn":"2026-12-12",""" +
                """"settings":{"theme":"dark","black_background":true}}""",
        ) as BackupReady

        assertEquals(SettingKey.THEME_PURE_BLACK, BackupTheme.effectiveChoice(ready.document.settings))
        assertTrue(ready.invalidSections.isEmpty())
    }

    @Test
    fun aLegacyFileWithOnlyTheFlagParsesAsPureBlack() {
        val ready = parseText(
            """{"formatName":"dastlauncher-backup","formatVersion":1,"appVersion":"1","writtenOn":"2026-12-12",""" +
                """"settings":{"black_background":true}}""",
        ) as BackupReady

        assertEquals(SettingKey.THEME_PURE_BLACK, BackupTheme.effectiveChoice(ready.document.settings))
        assertTrue(ready.invalidSections.isEmpty())
    }

    @Test
    fun aFileWithThePureBlackChoiceParsesAsPureBlack() {
        val ready = parseText(
            """{"formatName":"dastlauncher-backup","formatVersion":1,"appVersion":"1","writtenOn":"2026-12-12",""" +
                """"settings":{"theme":"pure_black"}}""",
        ) as BackupReady

        assertEquals(SettingKey.THEME_PURE_BLACK, BackupTheme.effectiveChoice(ready.document.settings))
        assertEquals(SettingKey.THEME_DARK, ready.document.settings.choices.getValue(SettingKey.THEME))
    }

    private fun BackupSettings.resolvedForTest(): BackupSettings = resolved()

    private companion object {
        val CHOICES = listOf(
            SettingKey.THEME_SYSTEM,
            SettingKey.THEME_LIGHT,
            SettingKey.THEME_DARK,
            SettingKey.THEME_PURE_BLACK,
        )
        const val YEAR: Int = 2026
        const val MONTH: Int = 12
        const val DAY: Int = 12
    }
}
