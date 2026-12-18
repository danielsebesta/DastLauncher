package dev.sebesta.dastlauncher.feature.glance

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

internal class GlanceClockStyleTest {
    @Test
    fun idsAreStable() {
        assertEquals(
            listOf(
                "default",
                "compact",
                "bold_two_line",
                "tonal_two_line",
                "weight_contrast",
                "spaced_thin",
                "spelled_out",
                "divider",
                "dot_matrix",
            ),
            GlanceClockStyle.entries.map { it.id },
        )
    }

    @Test
    fun nineStylesExistAndTheGridPadsItsLastRow() {
        assertEquals(9, GlanceClockStyle.entries.size)
    }

    @Test
    fun everyRetiredIdReadsAsTheDefault() {
        retiredIds.forEach { id -> assertEquals(id, GlanceClockStyle.Default, GlanceClockStyle.fromId(id)) }
    }

    @Test
    fun everyRetiredIdStoredByAnOlderBuildReadsAsTheDefault() {
        retiredIds.forEach { id -> assertEquals(id, GlanceClockStyle.Default, GlanceClockStyle.fromStored(id)) }
    }

    @Test
    fun everyRetiredNameStoredBeforeIdsExistedReadsAsTheDefault() {
        retiredNames.forEach { name -> assertEquals(name, GlanceClockStyle.Default, GlanceClockStyle.fromStored(name)) }
    }

    @Test
    fun noLiveStyleReusesARetiredId() {
        assertTrue(GlanceClockStyle.entries.none { it.id in retiredIds })
    }

    @Test
    fun everyLiveStyleSurvivesBeingStoredAndRead() {
        GlanceClockStyle.entries.forEach { style ->
            assertEquals(style, GlanceClockStyle.fromStored(style.id))
        }
    }

    @Test
    fun everyIdReadsBackAsItsStyle() {
        GlanceClockStyle.entries.forEach { style ->
            assertEquals(style, GlanceClockStyle.fromId(style.id))
        }
    }

    @Test
    fun anIdFromANewerVersionReadsAsTheDefault() {
        assertEquals(GlanceClockStyle.Default, GlanceClockStyle.fromId("neon_wobble"))
    }

    @Test
    fun aMissingIdReadsAsTheDefault() {
        assertEquals(GlanceClockStyle.Default, GlanceClockStyle.fromId(null))
    }

    @Test
    fun idsAreMatchedExactly() {
        assertEquals(GlanceClockStyle.Default, GlanceClockStyle.fromId("BOLD_TWO_LINE"))
    }

    @Test
    fun idsAreUnique() {
        assertEquals(GlanceClockStyle.entries.size, GlanceClockStyle.entries.map { it.id }.toSet().size)
    }

    @Test
    fun idsAreLowerSnakeCase() {
        assertTrue(GlanceClockStyle.entries.all { it.id.matches(Regex("[a-z]+(_[a-z]+)*")) })
    }

    @Test
    fun aStoredIdReadsAsItsStyle() {
        assertEquals(GlanceClockStyle.Divider, GlanceClockStyle.fromStored("divider"))
    }

    @Test
    fun aNameStoredBeforeIdsExistedStillReadsAsItsStyle() {
        assertEquals(GlanceClockStyle.BoldTwoLine, GlanceClockStyle.fromStored("BoldTwoLine"))
        assertEquals(GlanceClockStyle.Default, GlanceClockStyle.fromStored("Default"))
    }

    @Test
    fun anUnknownStoredValueReadsAsTheDefault() {
        assertEquals(GlanceClockStyle.Default, GlanceClockStyle.fromStored("neon_wobble"))
        assertEquals(GlanceClockStyle.Default, GlanceClockStyle.fromStored(null))
    }

    private val retiredIds = listOf("outline_two_line", "digit_grid", "vertical_column", "pill", "side_minutes")
    private val retiredNames = listOf("OutlineTwoLine", "DigitGrid", "VerticalColumn", "Pill", "SideMinutes")
}
