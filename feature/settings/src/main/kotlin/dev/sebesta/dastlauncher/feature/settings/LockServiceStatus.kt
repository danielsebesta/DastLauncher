package dev.sebesta.dastlauncher.feature.settings

internal interface LockServiceStatus {
    fun isEnabled(): Boolean
}

internal const val LOCK_SERVICE_CLASS_NAME: String =
    "dev.sebesta.dastlauncher.feature.home.gesture.LockAccessibilityService"
