package dev.sebesta.dastlauncher.feature.glance.clock

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.feature.glance.DotMatrixClockOptions
import dev.sebesta.dastlauncher.feature.glance.GlanceClockStyle
import dev.sebesta.dastlauncher.feature.glance.GlanceTapAction
import dev.sebesta.dastlauncher.feature.glance.StyledClock
import dev.sebesta.dastlauncher.feature.glance.preview.GlancePreviewTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The dot matrix: its own glyph grid, the options' floors, TalkBack hearing the time in words, and the matrix
 * shrinking to its width at a 200 % font instead of clipping the last digit.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h640dp-xhdpi")
internal class DotMatrixClockTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun everyDigitHasItsOwnGrid() {
        val patterns = ('0'..'9').map { DotMatrixGlyphs.patternOf(it.toString()) }
        assertEquals(patterns.size, patterns.toSet().size)
        patterns.forEach { pattern ->
            assertEquals(DotMatrixGlyphs.ROWS, pattern.size)
            assertTrue(pattern.all { row -> row.size == DotMatrixGlyphs.DIGIT_COLUMNS })
            assertTrue(pattern.any { row -> row.any { it } })
        }
    }

    @Test
    fun theTimeTakesTheColumnsItsGlyphsAndGapsNeed() {
        // Four digits, a one-column colon and a blank column between each pair of glyphs.
        assertEquals(25, DotMatrixGlyphs.columnsOf("14:30"))
        assertEquals(19, DotMatrixGlyphs.columnsOf("8:50"))
        assertEquals(25, DotMatrixGlyphs.patternOf("14:30").first().size)
    }

    @Test
    fun aCharacterWithNoGlyphContributesNoColumns() {
        assertEquals(DotMatrixGlyphs.columnsOf("14:30"), DotMatrixGlyphs.columnsOf("14:30PM"))
        assertEquals(0, DotMatrixGlyphs.columnsOf("PM"))
    }

    @Test
    fun theNumericDateDrawsInTheSameDots() {
        assertTrue(DotMatrixGlyphs.columnsOf("17.12.2026") > 0)
        assertTrue(DotMatrixGlyphs.columnsOf("12/17/2026") > 0)
        assertTrue(DotMatrixGlyphs.patternOf("17.12.2026").any { row -> row.any { it } })
    }

    @Test
    fun optionsAreKeptInsideTheRangeTheSettingsOffer() {
        val normalized = DotMatrixClockOptions(brightnessPercent = 0, dotSizePercent = 200).normalized()
        assertEquals(DotMatrixClockOptions.MIN_BRIGHTNESS_PERCENT, normalized.brightnessPercent)
        assertEquals(DotMatrixClockOptions.MAX_DOT_SIZE_PERCENT, normalized.dotSizePercent)
    }

    @Test
    fun talkBackHearsTheTimeInWords() {
        showClock()
        compose.onNodeWithContentDescription("14:30").assertExists()
    }

    @Test
    fun talkBackHearsTheDateWithTheTimeWhenTheDateIsInDots() {
        showClock(
            options = DotMatrixClockOptions(showDate = true),
            dateDots = "17.12.2026",
            date = "Thu 17 Dec",
        )
        compose.onNodeWithContentDescription("14:30, Thu 17 Dec").assertExists()
    }

    @Test
    fun atDoubleFontOnANarrowWidthTheMatrixShrinksInsteadOfClipping() {
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(density = 2f, fontScale = 2f)) {
                GlancePreviewTheme {
                    Box(modifier = Modifier.width(NARROW_WIDTH)) {
                        StyledClock(
                            clock = "14:30",
                            style = GlanceClockStyle.DotMatrix,
                            action = GlanceTapAction.ClockDefault,
                            onClick = {},
                            onLongClick = {},
                            dotMatrix = DotMatrixClockOptions(showSeconds = true, showDate = true),
                            dateDots = "17.12.2026",
                            date = "Thu 17 Dec",
                        )
                    }
                }
            }
        }
        val clockWidthPx = compose.onNodeWithContentDescription("14:30, Thu 17 Dec")
            .fetchSemanticsNode()
            .boundsInRoot
            .width
        assertTrue(
            "clock width $clockWidthPx px exceeds ${NARROW_WIDTH.value} dp",
            clockWidthPx <= NARROW_WIDTH.value * DENSITY,
        )
    }

    private fun showClock(
        options: DotMatrixClockOptions = DotMatrixClockOptions(),
        dateDots: String = "",
        date: String = "",
    ) {
        compose.setContent {
            GlancePreviewTheme {
                StyledClock(
                    clock = "14:30",
                    style = GlanceClockStyle.DotMatrix,
                    action = GlanceTapAction.ClockDefault,
                    onClick = {},
                    onLongClick = {},
                    dotMatrix = options,
                    dateDots = dateDots,
                    date = date,
                )
            }
        }
    }

    private companion object {
        const val DENSITY = 2f
        val NARROW_WIDTH = 200.dp
    }
}
