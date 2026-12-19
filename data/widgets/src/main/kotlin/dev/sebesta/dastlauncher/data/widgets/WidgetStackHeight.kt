package dev.sebesta.dastlauncher.data.widgets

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
