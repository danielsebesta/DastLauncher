package dev.sebesta.dastlauncher.feature.home.rail

/** The column of equal slots, in pixels. [top] is the top of the first slot. */
internal data class RailGeometry(
    val top: Float,
    val pitch: Float,
    val count: Int,
) {
    val bottom: Float get() = top + pitch * count

    /** Fractional slot number under [y]: 0.0 is the top of the first slot, 1.0 the top of the second. */
    fun position(y: Float): Float = (y - top) / pitch

    fun centerY(index: Int): Float = top + index * pitch + pitch / 2
}
