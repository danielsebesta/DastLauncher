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
                "bold_two_line",
                "outline_two_line",
                "tonal_two_line",
                "weight_contrast",
                "spaced_thin",
                "digit_grid",
                "vertical_column",
                "spelled_out",
                "pill",
                "side_minutes",
                "divider",
            ),
            GlanceClockStyle.entries.map { it.id },
        )
    }

    @Test
    fun aboutADozenStylesExist() {
        assertEquals(12, GlanceClockStyle.entries.size)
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
        assertEquals(GlanceClockStyle.DigitGrid, GlanceClockStyle.fromStored("digit_grid"))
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
}
