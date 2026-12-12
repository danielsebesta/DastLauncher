package dev.sebesta.dastlauncher.core.widgetlayout

import org.junit.Assert.assertEquals
import org.junit.Test

class WidgetStackHeightTest {
    @Test
    fun usesTheLargestMemberHeightClampedToBounds() {
        val stack = WidgetStack(listOf(SHORT_KEY, TALL_KEY))
        val heights = mapOf(SHORT_KEY to SHORT_HEIGHT_DP, TALL_KEY to TALL_HEIGHT_DP)

        assertEquals(
            TALL_HEIGHT_DP,
            WidgetStackHeight.of(stack, heights, ROOMY_BOUNDS),
        )
        assertEquals(
            ROOMY_BOUNDS.maxDp,
            WidgetStackHeight.of(
                stack,
                mapOf(SHORT_KEY to SHORT_HEIGHT_DP, TALL_KEY to OVERSIZE_HEIGHT_DP),
                ROOMY_BOUNDS,
            ),
        )
        assertEquals(
            ROOMY_BOUNDS.minDp,
            WidgetStackHeight.of(
                stack,
                mapOf(SHORT_KEY to UNDERSIZE_HEIGHT_DP, TALL_KEY to UNDERSIZE_HEIGHT_DP),
                ROOMY_BOUNDS,
            ),
        )
    }

    @Test
    fun prefersTheExplicitStackHeight() {
        val stack = WidgetStack(listOf(SHORT_KEY, TALL_KEY), explicitHeightDp = EXPLICIT_HEIGHT_DP)

        assertEquals(
            EXPLICIT_HEIGHT_DP,
            WidgetStackHeight.of(
                stack,
                mapOf(SHORT_KEY to SHORT_HEIGHT_DP, TALL_KEY to TALL_HEIGHT_DP),
                ROOMY_BOUNDS,
            ),
        )
    }
}

private const val SHORT_KEY = "short"
private const val TALL_KEY = "tall"
private const val SHORT_HEIGHT_DP = 80
private const val TALL_HEIGHT_DP = 160
private const val EXPLICIT_HEIGHT_DP = 120
private const val OVERSIZE_HEIGHT_DP = 900
private const val UNDERSIZE_HEIGHT_DP = 10
private val ROOMY_BOUNDS = WidgetHeightBounds(minDp = 64, maxDp = 500)
