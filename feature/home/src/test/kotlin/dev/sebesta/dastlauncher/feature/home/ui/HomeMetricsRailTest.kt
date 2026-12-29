package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.ui.unit.Density
import dev.sebesta.dastlauncher.core.model.RailLook
import dev.sebesta.dastlauncher.core.ui.rail.RailTokens
import dev.sebesta.dastlauncher.core.ui.rail.RailWindow
import dev.sebesta.dastlauncher.core.ui.rail.railFontPx
import dev.sebesta.dastlauncher.core.ui.rail.railGlyphHeight
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeMetricsRailTest {
    @Test
    fun theRailRunsFromTheStatusBarToTheButton() {
        PHONES.forEach { (width, height) ->
            val rail = metrics(width, height, entries = FULL_ALPHABET).layout.geometry

            assertEquals(STATUS_BAR + RailTokens.TopGap.value, rail.top, 1f)
            assertEquals(height - GESTURE_BAR - ACTION_BUTTON_ZONE, rail.bottom, 2f)
        }
    }

    @Test
    fun theRailMayFollowAFingerFromTheStatusBarToTheNavigationInset() {
        val metrics = metrics(width = 360f, height = 780f, entries = 10)

        assertEquals(metrics.topInset, metrics.layout.travelTop, 0f)
        assertEquals(metrics.windowHeight - metrics.bottomInset, metrics.layout.travelBottom, 0f)
        assertTrue(metrics.layout.travelBottom > metrics.layout.geometry.bottom)
    }

    @Test
    fun aTightRailStandsAboveTheButtonAndKeepsEveryLetterApart() {
        PHONES.forEach { (width, height) ->
            val rail = metrics(width, height, FULL_ALPHABET, RailLook(spacingPercent = 0)).layout.geometry

            assertEquals(height - GESTURE_BAR - ACTION_BUTTON_ZONE, rail.bottom, 2f)
            assertTrue("the star at ${rail.top}", rail.top > height / 5f)
            assertTrue(DENSITY.railGlyphHeight(rail.pitch) <= rail.pitch)
            assertEquals(RailLook().letterSp.toFloat(), DENSITY.railFontPx(rail.pitch), 0.01f)
        }
    }

    @Test
    fun aShortAlphabetStaysNearTheThumb() {
        val rail = metrics(393f, 852f, entries = 10).layout.geometry

        assertEquals(RailTokens.MaxPitch.value, rail.pitch, 0.01f)
        assertEquals(852f - GESTURE_BAR - ACTION_BUTTON_ZONE, rail.bottom, 2f)
    }

    @Test
    fun aLandscapeRailStillStartsBelowTheStatusBar() {
        val rail = metrics(852f, 393f, entries = FULL_ALPHABET).layout.geometry

        assertEquals(STATUS_BAR, rail.top, 0.01f)
        assertTrue(rail.pitch > 0f)
    }

    @Test
    fun aLargeRailIsWiderToTouchAndNoSizeFallsUnderTheMinimum() {
        val widths = RailLook.LetterRange.map { HomePreferences(railLook = RailLook(letterSp = it)).railWidthDp }

        assertTrue(widths.all { it >= 48 })
        assertEquals(HomePreferences().railWidthDp + 16, widths.last())
        assertEquals(0, HomePreferences(railLook = RailLook(letterSp = 23), showRail = false).railWidthDp)
    }

    @Test
    fun atFullSpacingEverySizeKeepsTheFullHeight() {
        val spans = RailLook.LetterRange.map { size ->
            val rail = metrics(393f, 852f, entries = FULL_ALPHABET, FULL.copy(letterSp = size)).layout.geometry
            rail.top to rail.bottom
        }

        assertEquals(1, spans.distinct().size)
    }

    private fun metrics(width: Float, height: Float, entries: Int, look: RailLook = FULL) = homeMetrics(
        window = RailWindow(width, height, 0f, 0f, STATUS_BAR, GESTURE_BAR),
        entryCount = entries,
        preferences = HomePreferences(railLook = look),
        headerHeight = 120,
        requestedOffset = 0f,
        density = DENSITY,
    )

    private companion object {
        val DENSITY = Density(1f)
        val PHONES = listOf(360f to 780f, 393f to 852f, 412f to 915f)
        val FULL = RailLook(spacingPercent = RailLook.FULL_SPACING_PERCENT)
        const val FULL_ALPHABET = 28
        const val STATUS_BAR = 32f
        const val GESTURE_BAR = 24f
        const val ACTION_BUTTON_ZONE = 88f
    }
}
