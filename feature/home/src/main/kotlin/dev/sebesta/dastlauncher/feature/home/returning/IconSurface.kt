package dev.sebesta.dastlauncher.feature.home.returning

import android.annotation.SuppressLint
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
        val painter = Painter()
        val view = SurfaceView(activity).apply {
            setZOrderOnTop(true)
            holder.setFormat(PixelFormat.TRANSLUCENT)
            holder.addCallback(painter)
        }
        val root = activity.window.decorView as ViewGroup
        root.addView(view, layoutOf(spot.bounds, root))
        try {
            val picture = spot.picture().asAndroidBitmap()
            if (painter.paint(picture)) whileDrawn(view.surfaceControl)
        } finally {
            view.postOnAnimation { view.postOnAnimation { root.removeView(view) } }
        }
    }

    @SuppressLint("RtlHardcoded")
    private fun layoutOf(bounds: Rect, root: ViewGroup): FrameLayout.LayoutParams {
        val origin = IntArray(2).also(root::getLocationOnScreen)
        return FrameLayout.LayoutParams(bounds.width.roundToInt(), bounds.height.roundToInt()).apply {
            leftMargin = bounds.left.roundToInt() - origin[0]
            topMargin = bounds.top.roundToInt() - origin[1]
            gravity = Gravity.TOP or Gravity.LEFT
        }
    }

    private class Painter : SurfaceHolder.Callback {
        private val sized = CompletableDeferred<SurfaceHolder>()

        suspend fun paint(picture: Bitmap): Boolean {
            val holder = sized.await()
            val canvas = holder.lockHardwareCanvas() ?: return false
            canvas.drawBitmap(picture, null, holder.surfaceFrame, null)
            holder.unlockCanvasAndPost(canvas)
            return true
        }

        override fun surfaceCreated(holder: SurfaceHolder) = Unit

        override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
            sized.complete(holder)
        }

        override fun surfaceDestroyed(holder: SurfaceHolder) = Unit
    }
}
