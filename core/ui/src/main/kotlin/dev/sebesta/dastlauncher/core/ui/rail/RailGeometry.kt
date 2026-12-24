package dev.sebesta.dastlauncher.core.ui.rail

data class RailGeometry(
    val top: Float,
    val pitch: Float,
    val count: Int,
) {
    val bottom: Float get() = top + pitch * count

    fun position(y: Float): Float = (y - top) / pitch

    fun onRail(y: Float): Float = y.coerceIn(top, bottom)

    fun centerY(index: Int): Float = top + index * pitch + pitch / 2
}
