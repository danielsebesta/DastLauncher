package dev.sebesta.dastlauncher.data.apps

interface LaunchIconSource {
    fun boundsOf(target: Any?, near: SourceBounds?): SourceBounds?

    fun onLaunched(target: Any?)
}
