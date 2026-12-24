package dev.sebesta.dastlauncher.feature.home.returning

import android.annotation.SuppressLint
import android.app.Activity
import android.graphics.BlendMode
import android.graphics.Color
import android.graphics.PixelFormat
import android.view.Gravity
import android.view.SurfaceControl
import android.view.SurfaceHolder
import android.view.SurfaceView
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.animation.core.animate
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.asAndroidBitmap
import dev.sebesta.dastlauncher.core.ui.launch.LandingSpot
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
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
        var icon: FlyingIcon? = null
        try {
            val picture = spot.picture().asAndroidBitmap()
            if (painter.clear()) {
                icon = FlyingIcon(view.surfaceControl, picture).apply { paint() }
                val flight = IconFlight(spot.bounds, Size(root.width.toFloat(), root.height.toFloat()))
                fly(icon, flight) { whileDrawn(view.surfaceControl) }
            }
        } finally {
            view.postOnAnimation {
                view.postOnAnimation {
                    icon?.close()
                    root.removeView(view)
                }
            }
        }
    }

    private suspend fun fly(icon: FlyingIcon, flight: IconFlight, whileFlying: suspend () -> Unit) = coroutineScope {
        icon.place(flight.boundsAt(progress = 0f))
        val flying = launch {
            animate(initialValue = 0f, targetValue = 1f, animationSpec = IconFlight.Spec) { progress, _ ->
                icon.place(flight.boundsAt(progress))
            }
        }
        whileFlying()
        flying.cancel()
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

        suspend fun clear(): Boolean {
            val holder = sized.await()
            val canvas = holder.lockHardwareCanvas() ?: return false
            canvas.drawColor(Color.TRANSPARENT, BlendMode.CLEAR)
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
