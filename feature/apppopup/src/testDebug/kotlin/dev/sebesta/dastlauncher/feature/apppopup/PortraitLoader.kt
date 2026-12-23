package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import dev.sebesta.dastlauncher.core.model.NotificationPicture
import dev.sebesta.dastlauncher.core.model.NotificationPictureKind
import dev.sebesta.dastlauncher.core.ui.notifications.NotificationPictureLoader

internal object PortraitLoader : NotificationPictureLoader {
    override fun cached(picture: NotificationPicture, sizePx: Int): ImageBitmap = portrait(picture, sizePx)

    override suspend fun load(picture: NotificationPicture, sizePx: Int): ImageBitmap = portrait(picture, sizePx)

    private fun portrait(picture: NotificationPicture, sizePx: Int): ImageBitmap {
        val side = sizePx.toFloat()
        val (top, bottom) = BACKDROPS[Math.floorMod(picture.identity, BACKDROPS.size)]
        val sky = Paint().apply {
            Brush.verticalGradient(listOf(top, bottom), endY = side).applyTo(Size(side, side), this, alpha = 1f)
        }
        val figure = Paint().apply { color = Color(0xFFFFF3E0) }
        return ImageBitmap(sizePx, sizePx).also { bitmap ->
            with(Canvas(bitmap)) {
                drawRect(Rect(Offset.Zero, Size(side, side)), sky)
                if (picture.kind == NotificationPictureKind.Image) {
                    drawCircle(Offset(side * 0.72f, side * 0.3f), side * 0.12f, figure)
                } else {
                    drawCircle(Offset(side / 2, side * 0.4f), side * 0.19f, figure)
                    drawCircle(Offset(side / 2, side * 1.02f), side * 0.36f, figure)
                }
            }
        }
    }

    private val BACKDROPS = listOf(
        Color(0xFFE57373) to Color(0xFF8E24AA),
        Color(0xFF4DB6AC) to Color(0xFF1565C0),
        Color(0xFFFFB74D) to Color(0xFFD84315),
    )
}
