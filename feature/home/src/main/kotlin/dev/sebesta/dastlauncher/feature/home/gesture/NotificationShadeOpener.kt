package dev.sebesta.dastlauncher.feature.home.gesture

interface NotificationShadeOpener {
    fun open(): Boolean

    fun openQuickSettings(): Boolean = false
}
