package dev.sebesta.dastlauncher.feature.home.returning

import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.graphics.Rect
import android.view.Surface
import android.view.SurfaceControl
import androidx.compose.ui.geometry.Rect as ComposeRect

internal class FlyingIcon(parent: SurfaceControl, private val picture: Bitmap) : AutoCloseable {
    private val control = SurfaceControl.Builder()
        .setName("DastLauncher landing icon")
        .setParent(parent)
        .setBufferSize(picture.width, picture.height)
        .setFormat(PixelFormat.RGBA_8888)
        .build()
    private val surface = Surface(control)
    private val whole = Rect(0, 0, picture.width, picture.height)
    private val placed = Rect()

    fun paint() {
        val canvas = surface.lockHardwareCanvas()
        canvas.drawBitmap(picture, null, whole, null)
        surface.unlockCanvasAndPost(canvas)
    }

    fun place(bounds: ComposeRect) {
        placed.set(bounds.left.toInt(), bounds.top.toInt(), bounds.right.toInt(), bounds.bottom.toInt())
        SurfaceControl.Transaction().use { transaction ->
            transaction.setGeometry(control, whole, placed, Surface.ROTATION_0)
                .setVisibility(control, true)
                .apply()
        }
    }

    override fun close() {
        surface.release()
        control.release()
    }
}
