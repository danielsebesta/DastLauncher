package dev.sebesta.dastlauncher.data.apps

import android.view.View

interface LaunchOrigin {
    fun attach(root: View)

    fun detach(root: View)
}
