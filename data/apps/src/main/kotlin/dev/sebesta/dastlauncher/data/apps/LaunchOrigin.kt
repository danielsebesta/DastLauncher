package dev.sebesta.dastlauncher.data.apps

import android.view.View

interface LaunchOrigin {
    fun attach(root: View, icons: LaunchIconSource)

    fun detach(root: View)

    fun startOf(target: Any?, near: SourceBounds?): LaunchStart

    fun onLaunched(target: Any?)
}
