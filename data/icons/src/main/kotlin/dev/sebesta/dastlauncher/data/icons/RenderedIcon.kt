package dev.sebesta.dastlauncher.data.icons

import android.graphics.Bitmap
import androidx.core.graphics.scale

internal class RenderedIcon(val bitmap: Bitmap, val kind: AppIconKind) {
    fun scaledTo(sizePx: Int): RenderedIcon =
        if (bitmap.width == sizePx) this else RenderedIcon(bitmap.scaledTo(sizePx), kind)
}

internal fun Bitmap.scaledTo(sizePx: Int): Bitmap = if (width == sizePx) this else scale(sizePx, sizePx, true)
