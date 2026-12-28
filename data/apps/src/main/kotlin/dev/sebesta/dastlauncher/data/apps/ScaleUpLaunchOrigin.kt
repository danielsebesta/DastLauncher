package dev.sebesta.dastlauncher.data.apps

import android.app.ActivityOptions
import android.os.Build
import android.view.View
import android.window.SplashScreen
import java.lang.ref.WeakReference
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class ScaleUpLaunchOrigin @Inject constructor() : LaunchOrigin {
    private var attached: Attached? = null

    override fun attach(root: View, icons: LaunchIconSource) {
        attached = Attached(WeakReference(root), icons)
    }

    override fun detach(root: View) {
        if (attached?.root?.get() === root) attached = null
    }

    override fun startOf(target: Any?, near: SourceBounds?): LaunchStart {
        val row = near?.takeIf { it.isVisible }
        val bounds = attached?.icons?.boundsOf(target, row)?.takeIf { it.isVisible } ?: row
        val root = attached?.root?.get()?.takeIf { it.isAttachedToWindow }
        return LaunchStart(bounds, root?.optionsFrom(bounds))
    }

    override fun onLaunched(target: Any?) {
        attached?.icons?.onLaunched(target)
    }

    private fun View.optionsFrom(bounds: SourceBounds?): ActivityOptions {
        if (bounds == null) {
            return ActivityOptions.makeScaleUpAnimation(this, width / 2, height / 2, 0, 0).showingItsIcon()
        }
        val origin = IntArray(2).also(::getLocationOnScreen)
        return ActivityOptions.makeScaleUpAnimation(
            this,
            bounds.left - origin[0],
            bounds.top - origin[1],
            bounds.right - bounds.left,
            bounds.bottom - bounds.top,
        ).showingItsIcon()
    }

    private fun ActivityOptions.showingItsIcon(): ActivityOptions = apply {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            splashScreenStyle = SplashScreen.SPLASH_SCREEN_STYLE_ICON
        }
    }

    private val SourceBounds.isVisible get() = right > left && bottom > top

    private class Attached(val root: WeakReference<View>, val icons: LaunchIconSource)
}
