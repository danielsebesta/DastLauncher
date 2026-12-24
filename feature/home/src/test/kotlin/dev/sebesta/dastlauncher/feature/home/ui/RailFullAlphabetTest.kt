package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.ui.unit.Density
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.core.ui.rail.railGlyphHeight
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import dev.sebesta.dastlauncher.feature.home.data.toHomeSections
import dev.sebesta.dastlauncher.feature.home.rail.railEntries
import org.junit.Assert.assertTrue
import org.junit.Test

class RailFullAlphabetTest {
    private val fullAlphabet = railEntries(
        (('A'..'Z').map { it.toString() } + AppSection.OTHER).map { AppSection(it, emptyList()) }.toHomeSections(),
    )

    private fun glyphFitsItsSlot(widthDp: Float, heightDp: Float, fontScale: Float): Boolean {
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
        val pitch = metrics.layout.geometry.pitch
        return density.railGlyphHeight(pitch) <= pitch
    }

    @Test
    fun everyLetterFitsItsSlotOnPhonesInPortraitAtEveryTextSize() {
        listOf(1f, 1.15f, 1.3f, 2f).forEach { fontScale ->
            assertTrue("360 x 780 dp at $fontScale", glyphFitsItsSlot(360f, 780f, fontScale))
            assertTrue("393 x 852 dp at $fontScale", glyphFitsItsSlot(393f, 852f, fontScale))
        }
    }

    @Test
    fun everyLetterFitsItsSlotInLandscapeAndSplitScreen() {
        listOf(1f, 2f).forEach { fontScale ->
            assertTrue("landscape at $fontScale", glyphFitsItsSlot(852f, 393f, fontScale))
            assertTrue("split screen at $fontScale", glyphFitsItsSlot(393f, 400f, fontScale))
        }
    }

    private companion object {
        const val DENSITY = 2.625f
        const val STATUS_BAR_DP = 32f
        const val GESTURE_BAR_DP = 24f
        const val HEADER_DP = 120f
    }
}
