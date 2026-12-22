package dev.sebesta.dastlauncher.feature.home.rail

internal data class BubblePath(
    val letterGap: Float,
    val fingerGap: Float,
    val edgePadding: Float,
    val coverMargin: Float,
    val returnCushion: Float,
    val hopLift: Float = 0f,
) {
    fun ahead(peak: Float, diameter: Float): Float = peak + letterGap + diameter / 2f

    fun behind(peak: Float, edgeDistance: Float, diameter: Float): Float =
        minOf(edgeDistance - fingerGap, peak - letterGap) - diameter / 2f

    fun centre(peak: Float, edgeDistance: Float, diameter: Float, hop: Float, safeWidth: Float): Float {
        val from = ahead(peak, diameter)
        val wanted = from + (behind(peak, edgeDistance, diameter) - from) * hop
        val nearest = diameter / 2f + edgePadding
        return wanted.coerceIn(nearest, (safeWidth - nearest).coerceAtLeast(nearest))
    }

    fun coveredFrom(safeWidth: Float, diameter: Float): Float = safeWidth - edgePadding - diameter - coverMargin

    fun lift(hop: Float): Float = hopLift * arc(hop)

    fun arc(hop: Float): Float = (ARC_HEIGHT * hop * (1f - hop)).coerceAtLeast(0f)

    companion object {
        private const val ARC_HEIGHT = 4f

        val None = BubblePath(0f, 0f, 0f, 0f, 0f)
    }
}
