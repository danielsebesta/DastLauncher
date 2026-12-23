package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.ui.unit.Density
import dev.sebesta.dastlauncher.core.ui.rail.RailTokens
import dev.sebesta.dastlauncher.core.ui.rail.railFontPx
import dev.sebesta.dastlauncher.core.ui.rail.railGlyphHeight
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeMetricsRailTest {
    @Test
    fun thePortraitRailTakesHalfTheWindowAndStandsAboveTheButton() {
        PHONES.forEach { (width, height) ->
            val metrics = metrics(width, height, entries = FULL_ALPHABET)
            val rail = metrics.layout.geometry
            val share = (rail.bottom - rail.top) / metrics.windowHeight

            assertTrue("$width x $height dp takes $share", share in 0.48f..0.51f)
            assertEquals(height - GESTURE_BAR - ACTION_BUTTON_ZONE, rail.bottom, 2f)
            assertTrue("the star at ${rail.top} is in the upper third", rail.top > height / 3f)
        }
    }

    @Test
    fun theLettersStayLargeAndApart() {
        val full = metrics(393f, 852f, entries = FULL_ALPHABET).layout.geometry.pitch
        val usual = metrics(393f, 852f, entries = USUAL_ALPHABET).layout.geometry.pitch

        assertTrue(DENSITY.railFontPx(full) >= 15f)
        assertTrue(DENSITY.railGlyphHeight(full) < full)
        assertEquals(RailTokens.GlyphFontSize.value, DENSITY.railFontPx(usual), 0.01f)
    }

    @Test
    fun aShortAlphabetStaysCompactInTheThumbZone() {
        val rail = metrics(393f, 852f, entries = 10).layout.geometry

        assertEquals(RailTokens.MaxPitch.value, rail.pitch, 0.01f)
        assertEquals(852f - GESTURE_BAR - ACTION_BUTTON_ZONE, rail.bottom, 2f)
    }

    @Test
    fun aLandscapeRailStillStartsBelowTheStatusBar() {
        val rail = metrics(852f, 393f, entries = FULL_ALPHABET).layout.geometry

        assertTrue(rail.top >= STATUS_BAR)
        assertTrue(rail.pitch > 0f)
    }

    @Test
    fun aWindowWithoutRoomStillGivesAFiniteSpan() {
        assertEquals(400f, railSpanTop(400f, windowHeight = 0f, usableHeight = 0f, compact = true), 0.001f)
        assertEquals(400f, railSpanTop(400f, windowHeight = 0f, usableHeight = -10f, compact = true), 0.001f)
    }

    private fun metrics(width: Float, height: Float, entries: Int) = homeMetrics(
        window = HomeWindow(width, height, 0f, 0f, STATUS_BAR, GESTURE_BAR),
        entryCount = entries,
        stripWidth = HomePreferences().railWidthDp.toFloat(),
        preferences = HomePreferences(),
        headerHeight = 120,
        requestedOffset = 0f,
        density = DENSITY,
    )

    private companion object {
        val DENSITY = Density(1f)
        val PHONES = listOf(360f to 780f, 393f to 852f, 412f to 915f)
        const val FULL_ALPHABET = 28
        const val USUAL_ALPHABET = 24
        const val STATUS_BAR = 32f
        const val GESTURE_BAR = 24f
        const val ACTION_BUTTON_ZONE = 88f
    }
}
