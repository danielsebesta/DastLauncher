package dev.sebesta.dastlauncher.data.apps

import android.app.ActivityOptions
import android.os.Bundle
import android.view.View
import java.lang.ref.WeakReference
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class ClipRevealLaunchOrigin @Inject constructor() : LaunchOrigin {
    private var root: WeakReference<View>? = null

    override fun attach(root: View) {
        this.root = WeakReference(root)
    }

    override fun detach(root: View) {
        if (this.root?.get() === root) this.root = null
    }

    fun options(bounds: SourceBounds?): Bundle? = activityOptions(bounds)?.toBundle()

    fun activityOptions(bounds: SourceBounds?): ActivityOptions? {
        val view = root?.get()?.takeIf { it.isAttachedToWindow } ?: return null
        val source = bounds?.takeIf { it.right > it.left && it.bottom > it.top } ?: return null
        return ActivityOptions.makeClipRevealAnimation(
            view,
            source.left,
            source.top,
            source.right - source.left,
            source.bottom - source.top,
        )
    }
}
