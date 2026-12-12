package dev.sebesta.dastlauncher.core.widgetlayout

/**
 * Uniform stack height: the largest member height, or the user's explicit stack height, clamped to [bounds].
 * Paging between pages must not shift Favourites or widgets below the stack.
 */
object WidgetStackHeight {
    fun of(
        stack: WidgetStack,
        memberHeightsDp: Map<String, Int>,
        bounds: WidgetHeightBounds,
    ): Int {
        val explicit = stack.explicitHeightDp
        val raw = if (explicit != null) {
            explicit
        } else {
            stack.memberKeys.maxOf { key ->
                memberHeightsDp[key] ?: bounds.minDp
            }
        }
        return bounds.clamp(raw)
    }
}
