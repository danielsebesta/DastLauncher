package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.ui.unit.Density
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import dev.sebesta.dastlauncher.feature.home.data.toHomeSections
import dev.sebesta.dastlauncher.feature.home.rail.RailThinning
import dev.sebesta.dastlauncher.feature.home.rail.railEntries
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RailFullAlphabetTest {
    private val fullAlphabet = railEntries(
        (('A'..'Z').map { it.toString() } + AppSection.OTHER).map { AppSection(it, emptyList()) }.toHomeSections(),
    )

    private fun thinnedCount(widthDp: Float, heightDp: Float, fontScale: Float): Int {
        val density = Density(DENSITY, fontScale)
        val metrics = with(density) {
            homeMetrics(
                window = HomeWindow(
                    width = widthDp * DENSITY,
                    height = heightDp * DENSITY,
                    leftInset = 0f,
                    rightInset = 0f,
                    topInset = STATUS_BAR_DP * DENSITY,
                    bottomInset = GESTURE_BAR_DP * DENSITY,
                ),
                entryCount = fullAlphabet.size,
                stripWidth = HomePreferences().railWidthDp * DENSITY,
                preferences = HomePreferences(),
                headerHeight = (HEADER_DP * DENSITY).toInt(),
                requestedOffset = 0f,
                density = density,
            )
        }
        val thinPitch = density.railThinPitch()
        return fullAlphabet.indices.count {
            RailThinning.isThinned(fullAlphabet, it, metrics.layout.geometry.pitch, thinPitch)
        }
    }

    @Test
    fun aCompactPhoneShowsEveryLetter() {
        assertEquals(0, thinnedCount(widthDp = 360f, heightDp = 780f, fontScale = 1f))
    }

    @Test
    fun aTypicalPhoneShowsEveryLetterUpToSlightlyLargerText() {
        assertEquals(0, thinnedCount(widthDp = 393f, heightDp = 852f, fontScale = 1f))
        assertEquals(0, thinnedCount(widthDp = 393f, heightDp = 852f, fontScale = 1.15f))
    }

    @Test
    fun largeTextOnACompactPhoneStillThinsSoGlyphsNeverOverlap() {
        assertTrue(thinnedCount(widthDp = 360f, heightDp = 780f, fontScale = 2f) > 0)
    }

    private companion object {
        const val DENSITY = 2.625f
        const val STATUS_BAR_DP = 32f
        const val GESTURE_BAR_DP = 24f
        const val HEADER_DP = 120f
    }
}
