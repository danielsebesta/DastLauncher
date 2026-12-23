package dev.sebesta.dastlauncher.data.apps

import android.app.ActivityOptions
import android.graphics.Rect
import android.os.Bundle

class LaunchStart(val bounds: SourceBounds?, val options: ActivityOptions?) {
    val optionsBundle: Bundle? get() = options?.toBundle()

    val sourceRect: Rect? get() = bounds?.let { Rect(it.left, it.top, it.right, it.bottom) }
}
