package dev.sebesta.dastlauncher.core.ui.rail

data class BubblePath(
    val letterGap: Float,
    val edgePadding: Float,
    val fingerGap: Float = 0f,
) {
    fun ahead(peak: Float, diameter: Float): Float = peak + letterGap + diameter / 2f

    fun behind(peak: Float, edgeDistance: Float, diameter: Float): Float =
        minOf(edgeDistance - fingerGap, peak - letterGap) - diameter / 2f

    fun centre(peak: Float, edgeDistance: Float, diameter: Float, dodge: Float, safeWidth: Float): Float {
        val from = ahead(peak, diameter)
        val wanted = from + (behind(peak, edgeDistance, diameter) - from) * dodge.coerceIn(0f, 1f)
        val nearest = diameter / 2f + edgePadding
        return wanted.coerceIn(nearest, (safeWidth - nearest).coerceAtLeast(nearest))
    }

    companion object {
        val None = BubblePath(0f, 0f)
    }
}
