package dev.sebesta.dastlauncher.data.widgets

object WidgetStackHeight {
    fun of(
        stack: WidgetStack,
        memberHeightsDp: Map<String, Int>,
        bounds: WidgetHeightBounds,
    ): Int = bounds.clamp(stack.memberKeys.maxOf { key -> memberHeightsDp[key] ?: bounds.minDp })
}
