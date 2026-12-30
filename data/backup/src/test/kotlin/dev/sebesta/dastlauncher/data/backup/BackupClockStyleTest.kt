package dev.sebesta.dastlauncher.data.backup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class BackupClockStyleTest {
    private val allStyles = listOf(
        SettingKey.CLOCK_STYLE_DEFAULT,
        SettingKey.CLOCK_STYLE_COMPACT,
        SettingKey.CLOCK_STYLE_BOLD_TWO_LINE,
        SettingKey.CLOCK_STYLE_TONAL_TWO_LINE,
        SettingKey.CLOCK_STYLE_WEIGHT_CONTRAST,
        SettingKey.CLOCK_STYLE_SPACED_THIN,
        SettingKey.CLOCK_STYLE_DOT_MATRIX,
        SettingKey.CLOCK_STYLE_SEGMENTS,
        SettingKey.CLOCK_STYLE_STRIPES,
        SettingKey.CLOCK_STYLE_RINGS,
        SettingKey.CLOCK_STYLE_DIVIDER,
    )

    @Test
    fun everyStyleIdRoundTripsThroughAnExportedFile() {
        allStyles.forEach { id ->
            assertEquals(id, roundTrip(id))
        }
    }

    @Test
    fun theIdsAreTheStylesOwnStableIds() {
        assertEquals("compact", roundTrip("compact"))
        assertEquals("dot_matrix", roundTrip("dot_matrix"))
        assertEquals("divider", roundTrip("divider"))
    }

    @Test
    fun aRetiredStyleIdReadsAsTheDefaultWhenExported() {
        retiredIds.forEach { id -> assertEquals(id, SettingKey.CLOCK_STYLE_DEFAULT, roundTrip(id)) }
    }

    @Test
    fun anOldFileNamingARetiredStyleStillRestoresEveryOtherSetting() {
        retiredIds.forEach { retired ->
            val written = BackupCodec.serialise(
                BackupCodec.export(request(otherSettings(SettingKey.CLOCK_STYLE_COMPACT))),
            )
            val oldFile = written.replace(CLOCK_STYLE_VALUE, "$1\"$retired\"")
            assertNotEquals(written, oldFile)

            val parsed = BackupCodec.parse(oldFile.encodeToByteArray())

            assertTrue(retired, parsed is BackupReady)
            val settings = (parsed as BackupReady).document.settings
            assertEquals(
                retired,
                SettingKey.CLOCK_STYLE_DEFAULT,
                settings.choices.getValue(SettingKey.GLANCE_CLOCK_STYLE),
            )
            assertEquals(retired, true, settings.flags.getValue(SettingKey.GLANCE_WEATHER))
            assertEquals(retired, SettingKey.BATTERY_OFF, settings.choices.getValue(SettingKey.GLANCE_BATTERY))
        }
    }

    @Test
    fun aKeptStyleInAnOldFileSurvivesUntouched() {
        val written = BackupCodec.serialise(BackupCodec.export(request(otherSettings(SettingKey.CLOCK_STYLE_DIVIDER))))

        val parsed = BackupCodec.parse(written.encodeToByteArray())

        assertTrue(parsed is BackupReady)
        val settings = (parsed as BackupReady).document.settings
        assertEquals(SettingKey.CLOCK_STYLE_DIVIDER, settings.choices.getValue(SettingKey.GLANCE_CLOCK_STYLE))
        assertEquals(true, settings.flags.getValue(SettingKey.GLANCE_WEATHER))
    }

    @Test
    fun anIdFromANewerBuildReadsAsTheDefault() {
        assertEquals(SettingKey.CLOCK_STYLE_DEFAULT, roundTrip("neon_wobble"))
    }

    @Test
    fun aFileWithoutAClockStyleReadsAsTheDefault() {
        val exported = BackupCodec.export(request(BackupSettings()))

        assertEquals(SettingKey.CLOCK_STYLE_DEFAULT, exported.settings.choices.getValue(SettingKey.GLANCE_CLOCK_STYLE))
    }

    private fun otherSettings(clockStyle: String) = BackupSettings(
        flags = mapOf(SettingKey.GLANCE_WEATHER to true),
        choices = mapOf(
            SettingKey.GLANCE_CLOCK_STYLE to clockStyle,
            SettingKey.GLANCE_BATTERY to SettingKey.BATTERY_OFF,
        ),
    )

    private fun roundTrip(id: String): String {
        val exported = BackupCodec.export(
            request(BackupSettings(choices = mapOf(SettingKey.GLANCE_CLOCK_STYLE to id))),
        )
        val parsed = BackupCodec.parse(BackupCodec.serialise(exported).encodeToByteArray())

        assertTrue(parsed is BackupReady)
        return (parsed as BackupReady).document.settings.choices.getValue(SettingKey.GLANCE_CLOCK_STYLE)
    }

    private fun request(settings: BackupSettings): ExportRequest = ExportRequest(
        appVersion = "1.0.0",
        writtenOn = LocalDate.of(2026, 12, 15),
        includeUsageHistory = false,
        settings = settings,
        webSearch = WebSearchChoice(defaultEngineId = WebSearchId.DUCKDUCKGO, engines = emptyList()),
        stored = StoredLauncherData(),
    )

    private companion object {
        val retiredIds =
            listOf("outline_two_line", "digit_grid", "vertical_column", "pill", "side_minutes", "spelled_out")
        val CLOCK_STYLE_VALUE = Regex("""("glance_clock_style"\s*:\s*)"compact"""")
    }
}
