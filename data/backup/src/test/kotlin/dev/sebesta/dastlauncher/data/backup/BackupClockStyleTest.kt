package dev.sebesta.dastlauncher.data.backup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/** The glance clock style travels as its stable id; an id this build does not know reads as the default face. */
class BackupClockStyleTest {
    private val allStyles = listOf(
        SettingKey.CLOCK_STYLE_DEFAULT,
        SettingKey.CLOCK_STYLE_BOLD_TWO_LINE,
        SettingKey.CLOCK_STYLE_OUTLINE_TWO_LINE,
        SettingKey.CLOCK_STYLE_TONAL_TWO_LINE,
        SettingKey.CLOCK_STYLE_WEIGHT_CONTRAST,
        SettingKey.CLOCK_STYLE_SPACED_THIN,
        SettingKey.CLOCK_STYLE_DIGIT_GRID,
        SettingKey.CLOCK_STYLE_VERTICAL_COLUMN,
        SettingKey.CLOCK_STYLE_SPELLED_OUT,
        SettingKey.CLOCK_STYLE_PILL,
        SettingKey.CLOCK_STYLE_SIDE_MINUTES,
        SettingKey.CLOCK_STYLE_DIVIDER,
    )

    @Test
    fun everyStyleIdRoundTripsThroughAnExportedFile() {
        allStyles.forEach { id ->
            assertEquals(id, roundTrip(id))
        }
    }

    @Test
    fun theNewIdsAreTheStylesOwnStableIds() {
        assertEquals("digit_grid", roundTrip("digit_grid"))
        assertEquals("spelled_out", roundTrip("spelled_out"))
        assertEquals("side_minutes", roundTrip("side_minutes"))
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
}
