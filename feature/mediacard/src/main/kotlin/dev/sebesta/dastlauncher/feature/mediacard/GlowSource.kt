package dev.sebesta.dastlauncher.feature.mediacard

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.scale
import kotlin.math.max
import kotlin.math.roundToInt

internal object GlowSource {
    const val LONGEST_SIDE_PX = 96

    fun of(cover: ImageBitmap): ImageBitmap {
        val longest = max(cover.width, cover.height)
        if (longest <= LONGEST_SIDE_PX) return cover
        val scale = LONGEST_SIDE_PX.toFloat() / longest
        val width = (cover.width * scale).roundToInt().coerceAtLeast(1)
        val height = (cover.height * scale).roundToInt().coerceAtLeast(1)
        return cover.asAndroidBitmap().scale(width, height).asImageBitmap()
    }
}
