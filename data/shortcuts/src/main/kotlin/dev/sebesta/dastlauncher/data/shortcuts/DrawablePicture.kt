package dev.sebesta.dastlauncher.data.shortcuts

import android.graphics.drawable.Drawable

internal fun Drawable.isPicture(): Boolean {
    val sample = toCircleBitmap(SAMPLE_SIZE)
    val pixels = IntArray(SAMPLE_SIZE * SAMPLE_SIZE)
    sample.getPixels(pixels, 0, SAMPLE_SIZE, 0, 0, SAMPLE_SIZE, SAMPLE_SIZE)
    sample.recycle()
    return hasManyColours(pixels)
}

internal fun hasManyColours(pixels: IntArray): Boolean {
    val visible = pixels.filter { it ushr ALPHA_SHIFT > HALF_VISIBLE }
    if (visible.isEmpty()) return false
    val mainColours = visible.groupingBy { it and COARSE_COLOUR }.eachCount().values.sortedDescending().take(2).sum()
    return mainColours < visible.size * SYMBOL_SHARE
}

private const val SAMPLE_SIZE = 48
private const val ALPHA_SHIFT = 24
private const val HALF_VISIBLE = 127
private const val COARSE_COLOUR = 0xE0E0E0
private const val SYMBOL_SHARE = 0.6f
