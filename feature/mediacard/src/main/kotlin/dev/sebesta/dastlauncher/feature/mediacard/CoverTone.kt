package dev.sebesta.dastlauncher.feature.mediacard

import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.scale
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

internal object CoverTone {
    const val LONGEST_SIDE_PX = 6
    private const val HALF = 0.5f
    private const val MAX_CHROMA = 0.075f
    private const val COLORFUL_CHROMA = 0.04f

    fun of(cover: ImageBitmap, container: Color): ImageBitmap {
        val small = shrink(cover.asAndroidBitmap())
        val pixels = IntArray(small.width * small.height)
        small.getPixels(pixels, 0, small.width, 0, 0, small.width, small.height)
        for (index in pixels.indices) pixels[index] = toned(Color(pixels[index]), container).toArgb()
        return Bitmap.createBitmap(pixels, small.width, small.height, Bitmap.Config.ARGB_8888).asImageBitmap()
    }

    fun toned(cover: Color, container: Color): Color {
        val source = cover.convert(ColorSpaces.Oklab)
        val base = container.convert(ColorSpaces.Oklab)
        val chroma = hypot(source.green, source.blue)
        val share = min(chroma / COLORFUL_CHROMA, 1f)
        val keep = if (chroma > MAX_CHROMA) MAX_CHROMA / chroma else 1f
        return Color(
            red = base.red,
            green = base.green + (source.green * keep - base.green) * share,
            blue = base.blue + (source.blue * keep - base.blue) * share,
            colorSpace = ColorSpaces.Oklab,
        ).convert(ColorSpaces.Srgb)
    }

    private fun shrink(cover: Bitmap): Bitmap {
        val readable = if (cover.config == Bitmap.Config.HARDWARE) cover.copy(Bitmap.Config.ARGB_8888, false) else cover
        var current = readable
        while (max(current.width, current.height) > LONGEST_SIDE_PX) {
            current = current.scale(halved(current.width), halved(current.height))
        }
        return current
    }

    private fun halved(side: Int): Int = (side * HALF).roundToInt().coerceAtLeast(1)
}
