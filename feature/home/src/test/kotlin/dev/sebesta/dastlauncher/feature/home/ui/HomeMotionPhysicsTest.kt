package dev.sebesta.dastlauncher.feature.home.ui

import dev.sebesta.dastlauncher.core.designsystem.motion.HomeMotionDefaults
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeMotionPhysicsTest {
    @Test
    fun theOverscrollCurveIsSoftMonotonicAndSaturatesAtItsMaximum() {
        val max = 96f
        val resistance = 110f
        val small = overscrollOffsetPx(40f, max, resistance)
        val medium = overscrollOffsetPx(resistance, max, resistance)
        val large = overscrollOffsetPx(10_000f, max, resistance)

        assertTrue(small > 0f)
        assertTrue(medium > small)
        assertTrue(medium < max)
        assertEquals(max, large, 0.01f)
        assertTrue(medium < max * 0.65f)
    }

    @Test
    fun overscrollRejectsNegativeAndNonFiniteInput() {
        assertEquals(0f, overscrollOffsetPx(-30f, 96f, 110f), 0f)
        assertEquals(0f, overscrollOffsetPx(Float.NaN, 96f, 110f), 0f)
        assertEquals(0f, overscrollOffsetPx(Float.POSITIVE_INFINITY, 96f, 110f), 0f)
        assertEquals(0f, overscrollOffsetPx(50f, 0f, 110f), 0f)
        assertEquals(0f, overscrollOffsetPx(50f, 96f, 0f), 0f)
    }

    @Test
    fun theHeaderBreathesLessThanTheFullHomeTravelAndClampsAtItsMaximum() {
        assertEquals(4f, overscrollHeaderExtraPx(48f, 96f, 8f), 0.001f)
        assertEquals(8f, overscrollHeaderExtraPx(200f, 96f, 8f), 0.001f)
        assertEquals(0f, overscrollHeaderExtraPx(-4f, 96f, 8f), 0f)
        assertEquals(0f, overscrollHeaderExtraPx(48f, 96f, 0f), 0f)
    }

    @Test
    fun searchDragProgressClampsToTheUnitRange() {
        assertEquals(0f, searchDragProgress(-50f, 190f), 0f)
        assertEquals(0f, searchDragProgress(0f, 190f), 0f)
        assertEquals(0.5f, searchDragProgress(95f, 190f), 0.001f)
        assertEquals(1f, searchDragProgress(400f, 190f), 0f)
        assertEquals(0f, searchDragProgress(50f, 0f), 0f)
        assertEquals(0f, searchDragProgress(Float.NaN, 190f), 0f)
    }

    @Test
    fun searchCommitsAtTheThresholdOrOnAFlickPastTheMinimumProgress() {
        assertTrue(shouldCommitSearch(0.42f, 0f, 0.42f, 900f, 0.30f))
        assertFalse(shouldCommitSearch(0.41f, 0f, 0.42f, 900f, 0.30f))
        assertTrue(shouldCommitSearch(0.31f, 1200f, 0.42f, 900f, 0.30f))
        assertFalse(shouldCommitSearch(0.29f, 1200f, 0.42f, 900f, 0.30f))
        assertFalse(shouldCommitSearch(0.35f, 899f, 0.42f, 900f, 0.30f))
        assertTrue(shouldCommitSearch(0.35f, 900f, 0.42f, 900f, 0.30f))
        assertTrue(shouldCommitSearch(0.8f, -5000f, 0.42f, 900f, 0.30f))
        assertFalse(shouldCommitSearch(Float.NaN, Float.NaN, 0.42f, 900f, 0.30f))
    }

    @Test
    fun homeSearchLayersMoveInOppositeDirectionsAndFadeTogether() {
        assertEquals(0f, searchHomeTranslationPx(0f, 270f), 0f)
        assertEquals(-270f, searchHomeTranslationPx(1f, 270f), 0f)
        assertEquals(-135f, searchHomeTranslationPx(0.5f, 270f), 0f)
        assertEquals(1f, searchHomeScale(0f, HomeMotionDefaults.SEARCH_HOME_SCALE), 0f)
        assertEquals(HomeMotionDefaults.SEARCH_HOME_SCALE, searchHomeScale(1f, 0.96f), 0f)
        assertEquals(1f, searchHomeAlpha(0f, 0f), 0f)
        assertEquals(0f, searchHomeAlpha(1f, 0f), 0f)

        assertEquals(192f, searchEnterTranslationPx(0f, 192f), 0f)
        assertEquals(0f, searchEnterTranslationPx(1f, 192f), 0f)
        assertEquals(0f, searchEnterAlpha(0f, 0f), 0f)
        assertEquals(1f, searchEnterAlpha(1f, 0f), 0f)
        assertEquals(0.5f, searchEnterAlpha(0.5f, 0f), 0f)
        assertEquals(0f, searchEnterTranslationPx(2f, 192f), 0f)
    }
}
