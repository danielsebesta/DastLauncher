package dev.sebesta.dastlauncher.data.icons

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Path
import androidx.core.graphics.createBitmap
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
/**
 * Android clip paths for [AppIconShape] when rasterising pack adaptive icons (design-system Compose shapes are not
 * available off the UI thread). Classic shapes match the tokens in `core/designsystem` ExpressiveShapes.kt.
 */
internal object IconShapeClipPath {
    fun pathFor(shape: AppIconShape, sizePx: Int): Path? = when (shape) {
        AppIconShape.System -> null

        AppIconShape.Circle -> Path().apply {
            val radius = sizePx / 2f
            addCircle(radius, radius, radius, Path.Direction.CW)
        }

        AppIconShape.Square -> Path().apply {
            addRect(0f, 0f, sizePx.toFloat(), sizePx.toFloat(), Path.Direction.CW)
        }

        AppIconShape.RoundedSquare -> roundedRect(sizePx, cornerRadiusFraction = 0.25f)

        AppIconShape.Squircle -> roundedRect(sizePx, cornerRadiusFraction = 0.4f)

        else -> roundedRect(sizePx, cornerRadiusFraction = 0.35f)
    }

    fun clip(source: Bitmap, shape: AppIconShape, sizePx: Int): Bitmap {
        val clip = pathFor(shape, sizePx) ?: return source
        val clipped = createBitmap(sizePx, sizePx)
        val canvas = Canvas(clipped)
        canvas.clipPath(clip)
        canvas.drawBitmap(source, 0f, 0f, null)
        return clipped
    }

    private fun roundedRect(sizePx: Int, cornerRadiusFraction: Float): Path {
        val radius = sizePx * cornerRadiusFraction
        return Path().apply {
            addRoundRect(0f, 0f, sizePx.toFloat(), sizePx.toFloat(), radius, radius, Path.Direction.CW)
        }
    }
}
