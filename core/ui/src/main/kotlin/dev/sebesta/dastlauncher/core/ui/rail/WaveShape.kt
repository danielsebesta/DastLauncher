package dev.sebesta.dastlauncher.core.ui.rail

data class WaveShape(
    val restInset: Float,
    val margin: Float,
    val baseShare: Float,
    val peakShare: Float,
) {
    val isActive: Boolean get() = peakShare > 0f

    fun depth(safeWidth: Float, edgeDistance: Float): Float {
        val wanted = safeWidth * baseShare + (edgeDistance - restInset).coerceAtLeast(0f)
        return wanted.coerceIn(0f, maxDepth(safeWidth))
    }

    fun peak(safeWidth: Float, edgeDistance: Float): Float = restInset + depth(safeWidth, edgeDistance)

    fun maxPeak(safeWidth: Float): Float = restInset + maxDepth(safeWidth)

    private fun maxDepth(safeWidth: Float): Float =
        minOf(safeWidth - margin - restInset, safeWidth * peakShare).coerceAtLeast(0f)

    companion object {
        val None = WaveShape(restInset = 0f, margin = 0f, baseShare = 0f, peakShare = 0f)
    }
}
