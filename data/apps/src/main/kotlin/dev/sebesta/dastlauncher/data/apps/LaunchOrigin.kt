package dev.sebesta.dastlauncher.data.apps

import android.view.View

/**
 * The window launches grow from. Home attaches its root view while it is created and detaches it when it is
 * destroyed; with none attached, an app opens with the system's default animation.
 */
interface LaunchOrigin {
    fun attach(root: View)

    fun detach(root: View)
}
