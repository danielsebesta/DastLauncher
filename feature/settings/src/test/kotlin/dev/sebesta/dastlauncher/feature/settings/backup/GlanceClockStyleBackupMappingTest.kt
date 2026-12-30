package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.data.backup.BackupSettings
import dev.sebesta.dastlauncher.data.backup.SettingKey
import dev.sebesta.dastlauncher.feature.glance.GlanceClockStyle
import org.junit.Assert.assertEquals
import org.junit.Test

class GlanceClockStyleBackupMappingTest {
    private val backupIds = setOf(
        SettingKey.CLOCK_STYLE_DEFAULT,
        SettingKey.CLOCK_STYLE_COMPACT,
        SettingKey.CLOCK_STYLE_BOLD_TWO_LINE,
        SettingKey.CLOCK_STYLE_TONAL_TWO_LINE,
        SettingKey.CLOCK_STYLE_WEIGHT_CONTRAST,
        SettingKey.CLOCK_STYLE_SPACED_THIN,
        SettingKey.CLOCK_STYLE_SEGMENTS,
        SettingKey.CLOCK_STYLE_STRIPES,
        SettingKey.CLOCK_STYLE_RINGS,
        SettingKey.CLOCK_STYLE_DIVIDER,
        SettingKey.CLOCK_STYLE_DOT_MATRIX,
    )

    @Test
    fun theBackupCatalogKnowsExactlyTheStyleIds() {
        assertEquals(backupIds, GlanceClockStyle.entries.map { it.id }.toSet())
    }

    @Test
    fun everyStyleSurvivesTheWire() {
        GlanceClockStyle.entries.forEach { style ->
            assertEquals(
                style,
                GlanceClockStyleBackupMapping.fromWire(wire(GlanceClockStyleBackupMapping.toWire(style))),
            )
        }
    }

    @Test
    fun theOldStylesKeepTheirWireNames() {
        assertEquals(SettingKey.CLOCK_STYLE_DEFAULT, GlanceClockStyleBackupMapping.toWire(GlanceClockStyle.Default))
        assertEquals(
            SettingKey.CLOCK_STYLE_BOLD_TWO_LINE,
            GlanceClockStyleBackupMapping.toWire(GlanceClockStyle.BoldTwoLine),
        )
    }

    @Test
    fun anIdFromANewerBackupReadsAsTheDefault() {
        assertEquals(GlanceClockStyle.Default, GlanceClockStyleBackupMapping.fromWire(wire("neon_wobble")))
    }

    @Test
    fun aRetiredStyleFromAnOlderBackupReadsAsTheDefault() {
        listOf(
            "outline_two_line",
            "digit_grid",
            "vertical_column",
            "pill",
            "side_minutes",
            "spelled_out",
        ).forEach { id ->
            assertEquals(id, GlanceClockStyle.Default, GlanceClockStyleBackupMapping.fromWire(wire(id)))
        }
    }

    @Test
    fun aFileWithoutTheChoiceReadsAsTheDefault() {
        assertEquals(GlanceClockStyle.Default, GlanceClockStyleBackupMapping.fromWire(BackupSettings()))
    }

    private fun wire(id: String) = BackupSettings(choices = mapOf(SettingKey.GLANCE_CLOCK_STYLE to id))
}
