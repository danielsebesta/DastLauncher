package dev.sebesta.dastlauncher.feature.widgets

import android.appwidget.AppWidgetProviderInfo
import dev.sebesta.dastlauncher.data.widgets.WidgetHeightMetrics
import dev.sebesta.dastlauncher.feature.widgets.resize.WidgetResizePolicy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class WidgetResizePolicyTest {
    @Test
    fun `only a provider that allows vertical resizing can be resized`() {
        assertFalse(WidgetResizePolicy.isVerticallyResizable(null))
        assertFalse(
            WidgetResizePolicy.isVerticallyResizable(
                providerInfo(resizeMode = AppWidgetProviderInfo.RESIZE_NONE),
            ),
        )
        assertFalse(
            WidgetResizePolicy.isVerticallyResizable(
                providerInfo(resizeMode = AppWidgetProviderInfo.RESIZE_HORIZONTAL),
            ),
        )
        assertTrue(
            WidgetResizePolicy.isVerticallyResizable(
                providerInfo(resizeMode = AppWidgetProviderInfo.RESIZE_VERTICAL),
            ),
        )
        assertTrue(
            WidgetResizePolicy.isVerticallyResizable(
                providerInfo(resizeMode = AppWidgetProviderInfo.RESIZE_BOTH),
            ),
        )
    }

    @Test
    fun `bounds convert the provider pixel limits to dp and cap at the window`() {
        val info = providerInfo(
            resizeMode = AppWidgetProviderInfo.RESIZE_BOTH,
            minResizeHeight = PROVIDER_MIN_DP * DENSITY.toInt(),
            maxResizeHeight = PROVIDER_MAX_DP * DENSITY.toInt(),
        )

        val bounds = WidgetResizePolicy.bounds(info, windowHeightDp = PORTRAIT_HEIGHT_DP, density = DENSITY)

        assertEquals(PROVIDER_MIN_DP, bounds.minDp)
        assertEquals(PROVIDER_MAX_DP, bounds.maxDp)
    }

    @Test
    fun `a height beyond the provider limits clamps to them`() {
        val info = providerInfo(
            resizeMode = AppWidgetProviderInfo.RESIZE_BOTH,
            minResizeHeight = PROVIDER_MIN_DP * DENSITY.toInt(),
            maxResizeHeight = PROVIDER_MAX_DP * DENSITY.toInt(),
        )
        val bounds = WidgetResizePolicy.bounds(info, windowHeightDp = PORTRAIT_HEIGHT_DP, density = DENSITY)

        assertEquals(PROVIDER_MIN_DP, bounds.clamp(TOO_SMALL_DP))
        assertEquals(PROVIDER_MAX_DP, bounds.clamp(TOO_LARGE_DP))
        assertEquals(IN_RANGE_DP, bounds.clamp(IN_RANGE_DP))
    }

    @Test
    fun `rotating from portrait to landscape re-clamps through the smaller window height`() {
        val info = providerInfo(resizeMode = AppWidgetProviderInfo.RESIZE_BOTH)
        val portrait = WidgetResizePolicy.bounds(info, windowHeightDp = PORTRAIT_HEIGHT_DP, density = DENSITY)
        val landscape = WidgetResizePolicy.bounds(info, windowHeightDp = LANDSCAPE_HEIGHT_DP, density = DENSITY)

        assertEquals(
            PORTRAIT_HEIGHT_DP * WidgetHeightMetrics.MAX_WINDOW_PERCENT / 100,
            portrait.maxDp,
        )
        assertEquals(
            LANDSCAPE_HEIGHT_DP * WidgetHeightMetrics.MAX_WINDOW_PERCENT / 100,
            landscape.maxDp,
        )
        assertEquals(TALL_DP, portrait.clamp(TALL_DP))
        assertEquals(landscape.maxDp, landscape.clamp(TALL_DP))
    }

    @Test
    fun `without a provider limit the floor is 64 dp`() {
        val info = providerInfo(resizeMode = AppWidgetProviderInfo.RESIZE_VERTICAL)

        val bounds = WidgetResizePolicy.bounds(info, windowHeightDp = PORTRAIT_HEIGHT_DP, density = DENSITY)

        assertEquals(WidgetHeightMetrics.FLOOR_HEIGHT_DP, bounds.minDp)
    }

    private companion object {
        const val DENSITY = 2f
        const val PROVIDER_MIN_DP = 96
        const val PROVIDER_MAX_DP = 200
        const val TOO_SMALL_DP = 10
        const val TOO_LARGE_DP = 999
        const val IN_RANGE_DP = 150
        const val TALL_DP = 400
        const val PORTRAIT_HEIGHT_DP = 800
        const val LANDSCAPE_HEIGHT_DP = 360
    }
}
