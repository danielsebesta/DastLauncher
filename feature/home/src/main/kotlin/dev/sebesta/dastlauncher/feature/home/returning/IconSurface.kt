package dev.sebesta.dastlauncher.feature.home.returning

import android.app.Activity
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.view.Gravity
import android.view.SurfaceControl
import android.view.SurfaceHolder
import android.view.SurfaceView
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.asAndroidBitmap
import dev.sebesta.dastlauncher.core.ui.launch.LandingSpot
import kotlinx.coroutines.CompletableDeferred
import kotlin.math.roundToInt

internal class IconSurface(private val activity: Activity) : IconCarrier {
    override suspend fun carry(spot: LandingSpot, whileDrawn: suspend (SurfaceControl) -> Unit) {
        val picture = spot.picture().asAndroidBitmap()
        val drawn = CompletableDeferred<SurfaceControl>()
        val view = SurfaceView(activity).apply {
            setZOrderOnTop(true)
            holder.setFormat(PixelFormat.TRANSLUCENT)
            holder.addCallback(Painter(picture) { drawn.complete(surfaceControl) })
        }
        val root = activity.window.decorView as ViewGroup
        root.addView(view, layoutOf(spot.bounds, root))
        try {
            whileDrawn(drawn.await())
        } finally {
            view.postOnAnimation { view.postOnAnimation { root.removeView(view) } }
        }
    }

    private fun layoutOf(bounds: Rect, root: ViewGroup): FrameLayout.LayoutParams {
        val origin = IntArray(2).also(root::getLocationOnScreen)
        return FrameLayout.LayoutParams(bounds.width.roundToInt(), bounds.height.roundToInt()).apply {
            leftMargin = bounds.left.roundToInt() - origin[0]
            topMargin = bounds.top.roundToInt() - origin[1]
            gravity = Gravity.TOP or Gravity.LEFT
        }
    }

    private class Painter(private val picture: Bitmap, private val onDrawn: () -> Unit) : SurfaceHolder.Callback {
        override fun surfaceCreated(holder: SurfaceHolder) = Unit

        override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
            val canvas = holder.lockHardwareCanvas() ?: return
            canvas.drawBitmap(picture, null, android.graphics.Rect(0, 0, width, height), null)
            holder.unlockCanvasAndPost(canvas)
            onDrawn()
        }

        override fun surfaceDestroyed(holder: SurfaceHolder) = Unit
    }
}
