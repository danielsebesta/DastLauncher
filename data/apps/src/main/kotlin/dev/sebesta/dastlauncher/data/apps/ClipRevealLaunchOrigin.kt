package dev.sebesta.dastlauncher.data.apps

import android.app.ActivityOptions
import android.os.Bundle
import android.view.View
import java.lang.ref.WeakReference
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Opens an app by revealing it from the row that was tapped (a clip reveal from the row's bounds), the way a launcher
 * without the system's recents animation can tie a launch to its source. The root view is held weakly: home's window
 * must never be kept alive by a launch.
 */
@Singleton
internal class ClipRevealLaunchOrigin @Inject constructor() : LaunchOrigin {
    private var root: WeakReference<View>? = null

    override fun attach(root: View) {
        this.root = WeakReference(root)
    }

    override fun detach(root: View) {
        if (this.root?.get() === root) this.root = null
    }

    /** Options that reveal the launch from [bounds], in the root window's coordinates; null without a source. */
    fun options(bounds: SourceBounds?): Bundle? {
        val view = root?.get()?.takeIf { it.isAttachedToWindow } ?: return null
        val source = bounds?.takeIf { it.right > it.left && it.bottom > it.top } ?: return null
        return ActivityOptions.makeClipRevealAnimation(
            view,
            source.left,
            source.top,
            source.right - source.left,
            source.bottom - source.top,
        ).toBundle()
    }
}
